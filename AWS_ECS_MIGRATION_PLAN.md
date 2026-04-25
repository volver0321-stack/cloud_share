# Cloud Share ECS Migration Plan

Cloud Share backend を、現在の EC2 + ECR + Docker Compose から、ALB + ECS へ移すための作業メモです。
目的は、実務寄りの構成を学びつつ、料金を増やしすぎないことです。

秘密値はこのファイルに書きません。

## 方針

採用する最小構成:

```text
CloudFront
  ├─ /              -> S3 frontend
  └─ /api/v1.0/*    -> ALB
                        -> ECS task in private subnet
                           -> Spring Boot backend
                           -> NAT Gateway -> Clerk / Stripe
                           -> S3 / DynamoDB
```

割り切ること:

```text
Backend task は 1 個
Auto Scaling なし
Private subnet は最初 1 個
NAT Gateway は 1 個
AZ 障害時の継続稼働は最初は捨てる
```

ALB は仕様上、複数 AZ の public subnet を選ぶ前提で作ります。
ただし backend task は 1 個だけで開始します。

## 既存構成

今すでに動いているもの:

```text
S3 frontend bucket
CloudFront distribution
ECR repository: cloud-share-backend-dev
EC2 backend instance
Elastic IP
DynamoDB tables
S3 file bucket
GitHub Actions -> ECR push
```

既存 EC2 は移行完了まで残します。
ECS が安定するまではロールバック先として使います。

## 料金最小化メモ

増える可能性が高い料金:

```text
ALB: 無料枠内なら軽い。無料枠終了後は月額が出る
NAT Gateway: 時間課金が大きい。1 台だけにする
ECS/Fargate: task の vCPU/Memory 分だけ
CloudWatch Logs: ログ量に比例
```

料金を抑えるためにやること:

```text
NAT Gateway は 1 台だけ
ECS desired count は 1
Auto Scaling は作らない
CloudWatch Logs retention を短めに設定する
ECR lifecycle policy で古い image を削除する
旧 EC2 は移行完了後に停止し、Elastic IP は不要になったら解放する
AWS Budgets で月 $30 or $50 のアラートを設定する
```

注意:

```text
EC2 instance は停止中なら compute 料金は基本止まる
EBS volume、Elastic IP、Snapshot は残ると課金される
Elastic IP は不要になったら release する
NAT Gateway と ALB は作ったままなら課金される
```

## 移行ステップ

### 1. 予算アラート

AWS Budgets で月額アラートを作ります。

```text
Budget type: Cost budget
Period: Monthly
Amount: 30 USD or 50 USD
Alert: 50%, 80%, 100%
```

### 2. VPC

新規 VPC を作るか、既存 VPC を使います。
学習としてきれいに分けるなら新規 VPC がわかりやすいです。

最小構成:

```text
Public subnet A
Public subnet C
Private subnet A
Internet Gateway
NAT Gateway x 1
```

Route table:

```text
Public route table:
  0.0.0.0/0 -> Internet Gateway

Private route table:
  0.0.0.0/0 -> NAT Gateway
```

### 3. Security Groups

ALB security group:

```text
Inbound:
  HTTP 80 from 0.0.0.0/0
  HTTPS 443 from 0.0.0.0/0

Outbound:
  8080 to ECS task security group
```

ECS task security group:

```text
Inbound:
  TCP 8080 from ALB security group only

Outbound:
  HTTPS 443 to 0.0.0.0/0
```

最初は CloudFront から ALB への制限は後回しでよいです。
安定後、CloudFront managed prefix list で絞ることを検討します。

### 4. ALB

Application Load Balancer を作ります。

```text
Scheme: Internet-facing
Subnets: public subnet A, public subnet C
Listener: HTTP 80
```

HTTPS は最初は CloudFront 側で終端しているため、ALB は HTTP でも動きます。
後で ACM 証明書を使って ALB HTTPS 化してもよいです。

Target group:

```text
Type: IP
Protocol: HTTP
Port: 8080
Health check path: /api/v1.0/actuator/health
Expected code: 200
```

### 5. ECS

ECS Cluster を作ります。

最初は Fargate が楽です。
EC2 料金をさらに詰めたい場合は ECS on EC2 に切り替えます。

現在の実作業では、料金を抑えるため ECS on EC2 を採用しています。

```text
Cluster: cloud-share-dev-cluster
Capacity: EC2 capacity provider / Auto Scaling Group
EC2 desired/min/max: 1 / 1 / 1
EC2 instance: ECS Instance - cloud-share-dev-cluster
Container instance status: ACTIVE 確認済み
Terraform: 使わない。AWS Console で作業する
```

Task Definition:

```text
Image: 952409746891.dkr.ecr.ap-northeast-1.amazonaws.com/cloud-share-backend-dev:latest
Container port: 8080
CPU/Memory: まずは小さめ
Log driver: awslogs
```

ECS on EC2 の t3.micro では ECS container instance の登録メモリが小さいため、task / container memory は 0.75 GB から開始しました。
3 GB の task definition は `TaskFailedToStart: RESOURCE:MEMORY` で起動できませんでした。

Environment variables:

```text
SPRING_PROFILES_ACTIVE=aws
AWS_REGION=ap-northeast-1
AWS_SDK_LOAD_CONFIG=true
DYNAMODB_ENDPOINT=
DYNAMODB_TABLE_PREFIX=cloud-share-dev
S3_BUCKET_NAME=cloud-share-files-dev-test
APP_CORS_ALLOWED_ORIGINS=https://d1uawmos7ntf3t.cloudfront.net
```

Secrets:

```text
CLERK_ISSUER
CLERK_JWKS_URL
CLERK_WEB_HOOK_SECRET
CLERK_SECRET_KEY
STRIPE_SECRET_KEY
STRIPE_WEBHOOK_SECRET
STRIPE_CHECKOUT_SUCCESS_URL
STRIPE_CHECKOUT_CANCEL_URL
```

Secrets は ECS の plain environment ではなく、可能なら Secrets Manager or SSM Parameter Store に置きます。

Service:

```text
Desired tasks: 1
Subnets: private subnet A
Assign public IP: disabled
Load balancer: ALB target group
Auto scaling: none
```

ECS on EC2 での Service 作成時は、Fargate ではなく EC2 capacity provider または Launch type EC2 を選びます。

EC2 1台構成なので、deployment は同時に新旧 task を並べられない前提に寄せます。

```text
Service name: cloud-share-dev-backend-service
Desired tasks: 1
Compute: EC2 capacity provider or Launch type EC2
Minimum healthy percent: 0
Maximum percent: 100
Auto scaling: none
```

Console / CloudFormation で `Maximum percent` に 100 より大きい値を求められる場合は 101 で作成します。
Desired tasks 1 のため、実質的には同時に多数の task を増やす設定ではありません。

Load balancer は既存 ALB / target group に紐づけます。

```text
Load balancer type: Application Load Balancer
Container: backend
Container port: 8080
Target group: backend 用 target group
```

Target group type と Task Definition の network mode は合わせます。

```text
Target group type: ip       -> network mode: awsvpc
Target group type: instance -> network mode: bridge or host
```

### 5.1 現在の途中経過

2026-04-25 時点の確認済み内容:

```text
[x] Terraform は使わない方針に変更
[x] ECS Cluster は ECS on EC2 で作成
[x] EC2 capacity は min 1 / max 1
[x] ECS Instance - cloud-share-dev-cluster が起動済み
[x] ECS container instance が ACTIVE
[x] Task Definition の新 revision を作成
[x] Task Definition memory を 0.75 GB に調整
[x] Container backend の Environment variables を確認
[x] ValueFrom を使って SSM Parameter を参照する方針を確認
[x] ECS Service 作成
[x] Task RUNNING 確認
[x] Target group healthy 確認
[x] ALB DNS で health check 確認
[x] CloudFront /api/v1.0/* を ALB origin に変更
[x] CloudFront 経由で health check 確認
[x] 旧 EC2 停止後も基本機能が動作することを確認
```

Task Definition の環境変数は、Console 上では Environment variables の一覧にまとまって表示されます。
SSM Parameter を参照する値は、通常の Value ではなく ValueFrom を選びます。

```text
通常の環境変数:
  Name: SPRING_PROFILES_ACTIVE
  Value type: Value
  Value: aws

SSM Parameter 参照:
  Name: CLERK_SECRET_KEY
  Value type: ValueFrom
  Value: arn:aws:ssm:ap-northeast-1:952409746891:parameter/cloud-share/dev/CLERK_SECRET_KEY
```

ValueFrom を使うと、Task Definition JSON では containerDefinitions[].secrets に入ります。
Value に `/cloud-share/dev/...` を直接入れると、アプリには secret の中身ではなくその文字列が渡るので注意します。

SSM Parameter から読むもの:

```text
CLERK_ISSUER=/cloud-share/dev/CLERK_ISSUER
CLERK_JWKS_URL=/cloud-share/dev/CLERK_JWKS_URL
CLERK_WEB_HOOK_SECRET=/cloud-share/dev/CLERK_WEB_HOOK_SECRET
CLERK_SECRET_KEY=/cloud-share/dev/CLERK_SECRET_KEY
STRIPE_SECRET_KEY=/cloud-share/dev/STRIPE_SECRET_KEY
STRIPE_WEBHOOK_SECRET=/cloud-share/dev/STRIPE_WEBHOOK_SECRET
STRIPE_CHECKOUT_SUCCESS_URL=/cloud-share/dev/STRIPE_CHECKOUT_SUCCESS_URL
STRIPE_CHECKOUT_CANCEL_URL=/cloud-share/dev/STRIPE_CHECKOUT_CANCEL_URL
```

Console が ARN を求める場合の形式:

```text
arn:aws:ssm:ap-northeast-1:952409746891:parameter/cloud-share/dev/CLERK_SECRET_KEY
```

Task execution role には、SSM Parameter を読む権限が必要です。

```text
ssm:GetParameters
kms:Decrypt  # SecureString で customer managed KMS key を使っている場合
```

次にやること:

```text
1. Clerk webhook / Stripe webhook の送信先を必要に応じて確認する
2. 数日安定後、Elastic IP を解放する
3. 不要な EBS / Snapshot を削除する
4. 完全に不要になったら旧 EC2 を terminate する
5. GitHub Actions を ECS service update に変更する
```

### 6. IAM

ECS task execution role:

```text
ECR pull
CloudWatch Logs write
Secrets Manager / SSM read
```

ECS task role:

```text
S3 file bucket access
DynamoDB cloud-share-dev-* access
```

既存 EC2 role の権限を参考にしますが、ECS task role 用に分けます。

### 7. CloudFront 切り替え

ECS service が healthy になったら、CloudFront の `/api/v1.0/*` origin を ALB DNS に変更します。

```text
Before:
  /api/v1.0/* -> EC2 Elastic IP:8080

After:
  /api/v1.0/* -> ALB DNS
```

切り替え後:

```bash
curl -i https://d1uawmos7ntf3t.cloudfront.net/api/v1.0/actuator/health
```

主要機能確認:

```text
Sign in / sign up
Dashboard
File upload
My files
File preview/download
File delete
Public file link
Checkout
Account delete
Clerk webhook
Stripe webhook
```

### 8. GitHub Actions

現在:

```text
build backend image
push to ECR
```

ECS 移行後:

```text
build backend image
push to ECR
aws ecs update-service --force-new-deployment
aws ecs wait services-stable
```

SSH deploy は使わない方針です。
GitHub Actions は OIDC で AWS IAM Role を assume して ECS API を呼びます。

追加で必要な GitHub secret / variable:

```text
ECS_CLUSTER_NAME
ECS_SERVICE_NAME
```

IAM Role には ECS deploy 用の権限を追加します。

GitHub Actions workflow は ECR push 後に `cloud-share-dev-backend-service` を force new deployment し、service stable まで待ちます。

必要な ECS deploy 権限:

```text
ecs:UpdateService
ecs:DescribeServices
```

### 8.1 Frontend CI/CD

frontend も GitHub Actions で自動 deploy します。

完成形:

```text
master に frontend 変更を merge
  -> npm ci
  -> npm run build
  -> S3 sync
  -> CloudFront invalidation
```

workflow 予定:

```text
.github/workflows/frontend-s3.yml
```

2026-04-25 に workflow を追加済みです。

trigger:

```text
workflow_dispatch
push to master:
  frontend/**
  .github/workflows/frontend-s3.yml
```

build env:

```text
VITE_API_BASE_URL=/api/v1.0
VITE_CLERK_PUBLISHABLE_KEY=<GitHub Secret or Variable>
```

deploy target:

```text
S3 bucket: cloud-share-frontend-dev-test
CloudFront distribution: E362CUSTCAOVAP
```

GitHub Actions steps:

```text
checkout
setup-node
npm ci in frontend
npm run build in frontend
aws s3 sync frontend/dist s3://cloud-share-frontend-dev-test --delete
aws cloudfront create-invalidation --distribution-id E362CUSTCAOVAP --paths "/*"
```

GitHub repository secrets / variables:

```text
AWS_GITHUB_ACTIONS_ROLE_ARN
VITE_CLERK_PUBLISHABLE_KEY
```

`VITE_CLERK_PUBLISHABLE_KEY` は GitHub Secret または Repository variable のどちらでも渡せます。

AWS IAM Role に追加する frontend deploy 権限:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "s3:ListBucket"
      ],
      "Resource": "arn:aws:s3:::cloud-share-frontend-dev-test"
    },
    {
      "Effect": "Allow",
      "Action": [
        "s3:PutObject",
        "s3:DeleteObject"
      ],
      "Resource": "arn:aws:s3:::cloud-share-frontend-dev-test/*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "cloudfront:CreateInvalidation"
      ],
      "Resource": "arn:aws:cloudfront::952409746891:distribution/E362CUSTCAOVAP"
    }
  ]
}
```

### 8.2 CI/CD 完成形

最終的な deploy flow:

```text
Backend:
  master merge
    -> GitHub Actions
    -> Docker build
    -> ECR push
    -> ECS service update
    -> ECS が新 task を起動

Frontend:
  master merge
    -> GitHub Actions
    -> Vite build
    -> S3 sync
    -> CloudFront invalidation
```

この形にすると、GitHub Actions は AWS API のみを使います。
EC2 への SSH deploy は不要にします。

### 9. 旧 EC2 の扱い

ECS 切り替え直後は旧 EC2 を残します。
2026-04-25 に旧 EC2 を停止し、CloudFront 経由の基本機能が ECS のまま動作することを確認済みです。

短期ロールバック:

```text
CloudFront /api/v1.0/* origin を旧 EC2 Elastic IP に戻す
```

数日安定確認後:

```text
旧 EC2 stop
Elastic IP release
不要な EBS volume 削除
不要な snapshot 削除
Security Group の 22番設定を削除
```

完全に不要になったら terminate します。

## チェックリスト

```text
[ ] AWS Budgets 作成
[ ] VPC / subnet / route table 作成
[ ] NAT Gateway 1台作成
[ ] ALB security group 作成
[ ] ECS task security group 作成
[x] ALB 作成
[x] Target group 作成
[x] ECS Cluster 作成
[x] Task Definition 作成
[x] ECS Service 作成 desired count 1
[x] ECS task healthy 確認
[x] CloudFront /api/v1.0/* を ALB origin に変更
[x] アプリ主要機能確認
[x] GitHub Actions を ECS update-service に変更
[x] GitHub Actions で frontend S3 deploy を追加
[x] 旧 EC2 を停止
[ ] Elastic IP 解放
[ ] 不要リソース削除
```
