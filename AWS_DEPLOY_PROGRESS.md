 # Cloud Share AWS Deploy Progress

Cloud Share を AWS に移していく作業ログです。

このファイルには、AWS リソース名、現在の構成、完了した作業、次にやる作業をまとめます。
秘密値は書きません。

## 現在の全体像

```text
User
  |
  | HTTPS
  v
CloudFront
  |
  +-- /                 -> S3 frontend bucket
  |
  +-- /api/v1.0/*       -> backend on EC2
                            |
                            +-- S3 file bucket
                            +-- DynamoDB tables
                            +-- Stripe
                            +-- Clerk
```

現時点では frontend の AWS 配信は完了済みです。
backend は EC2 作成と IAM Role 付与まで進行中で、次に backend container 起動確認を行います。

## AWS基本情報

```text
AWS account id: 952409746891
AWS CLI profile: cloud-share
Region: ap-northeast-1
Environment prefix: cloud-share-dev
```

ローカルの AWS 接続確認:

```bash
aws sts get-caller-identity --profile cloud-share --region ap-northeast-1
```

EC2 内では IAM Role を使うため、アクセスキーは置きません。

```bash
aws sts get-caller-identity
```

期待する ARN の例:

```text
arn:aws:sts::952409746891:assumed-role/cloud-share-backend-dev-role/<instance-id>
```

## Frontend

frontend は S3 + CloudFront で配信します。
EC2 では frontend container は起動しません。

```text
Frontend deploy bucket: cloud-share-frontend-dev-test
CloudFront distribution id: E362CUSTCAOVAP
CloudFront domain: d1uawmos7ntf3t.cloudfront.net
Frontend URL: https://d1uawmos7ntf3t.cloudfront.net/
```

S3 bucket 方針:

```text
Bucket public access: blocked
S3 static website hosting: not used
CloudFront OAC: used
Origin: cloud-share-frontend-dev-test.s3.ap-northeast-1.amazonaws.com
```

CloudFront 設定:

```text
Default root object: index.html
Custom error response: 403 -> /index.html -> 200
Custom error response: 404 -> /index.html -> 200
Viewer protocol policy: Redirect HTTP to HTTPS
```

確認済み:

```text
https://d1uawmos7ntf3t.cloudfront.net/             -> 200
https://d1uawmos7ntf3t.cloudfront.net/dashboard    -> 200
https://d1uawmos7ntf3t.cloudfront.net/subscription -> 200
```

`/dashboard` や `/subscription` は、実ファイルが S3 にないため CloudFront の error response 経由で `index.html` を返します。
これは React Router の SPA として正しい状態です。

### Frontend Build

Vite の API base path は相対パスのままにします。

```env
VITE_API_BASE_URL=/api/v1.0
```

理由:

```text
CloudFront に /api/v1.0/* の backend origin を追加できる
CORS を増やしにくい
backend URL を frontend build に直書きしなくて済む
```

Clerk publishable key は frontend build 時に `import.meta.env.VITE_CLERK_PUBLISHABLE_KEY` として JavaScript に埋め込まれます。
publishable key はフロントに出てよいキーです。
secret key は frontend に渡しません。

frontend デプロイ:

```bash
cd /Users/nakamurakeisuke/Desktop/cloud_share
set -a
source .env.aws
set +a
cd frontend
npm run build
aws s3 sync dist s3://cloud-share-frontend-dev-test \
  --delete \
  --profile cloud-share \
  --region ap-northeast-1
```

すぐ反映したい場合:

```bash
aws cloudfront create-invalidation \
  --distribution-id E362CUSTCAOVAP \
  --paths "/*" \
  --profile cloud-share
```

## Clerk

CloudFront URL を Clerk に追加します。

```text
Application origin:
https://d1uawmos7ntf3t.cloudfront.net
```

User redirects:

```text
After sign-up fallback: /dashboard
After sign-in fallback: /dashboard
After logo click: /
```

Application paths:

```text
Home URL: blank
Unauthorized sign in URL: blank
```

このアプリは専用の `/sign-in` route を持たず、`clerk.openSignIn()` / `clerk.openSignUp()` と `RedirectToSignIn` を使います。

## S3 File Storage

ユーザーアップロードファイル用 bucket:

```text
S3_BUCKET_NAME=cloud-share-files-dev-test
```

方針:

```text
S3 bucket は public にしない
ファイル公開判定は DynamoDB の metadata と backend の認可で行う
最初は presigned URL ではなく backend 経由で getObject する
```

EC2 IAM Role から確認:

```bash
aws s3 ls s3://cloud-share-files-dev-test --region ap-northeast-1
```

空 bucket の場合は何も表示されません。
エラーが出なければ OK です。

## DynamoDB

table prefix:

```text
DYNAMODB_TABLE_PREFIX=cloud-share-dev
```

アプリが使うテーブル:

```text
cloud-share-dev-files
cloud-share-dev-profiles
cloud-share-dev-user-credits
cloud-share-dev-payments
```

`dynamodb:ListTables` は IAM policy に追加しない方針です。
確認は `describe-table` で行います。

EC2 IAM Role から確認:

```bash
aws dynamodb describe-table \
  --table-name cloud-share-dev-files \
  --region ap-northeast-1 \
  --query "Table.TableName"
```

```bash
aws dynamodb describe-table \
  --table-name cloud-share-dev-profiles \
  --region ap-northeast-1 \
  --query "Table.TableName"
```

```bash
aws dynamodb describe-table \
  --table-name cloud-share-dev-user-credits \
  --region ap-northeast-1 \
  --query "Table.TableName"
```

```bash
aws dynamodb describe-table \
  --table-name cloud-share-dev-payments \
  --region ap-northeast-1 \
  --query "Table.TableName"
```

## EC2 Backend

backend 実行用 EC2:

```text
EC2 name: cloud-share-backend-dev
EC2 instance id: i-0c081c23578b921f1
AMI: Amazon Linux 2023
Default user: ec2-user
```

SSH:

```bash
ssh -i ~/.ssh/cloud-share-dev-key.pem ec2-user@<PUBLIC_IPV4>
```

秘密鍵:

```text
~/.ssh/cloud-share-dev-key.pem
```

秘密鍵の権限:

```bash
chmod 400 ~/.ssh/cloud-share-dev-key.pem
```

Docker install:

```bash
sudo dnf update -y
sudo dnf install -y docker git
sudo systemctl enable --now docker
sudo usermod -aG docker ec2-user
exit
```

入り直して確認:

```bash
docker --version
docker ps
```

## EC2 IAM Role

EC2 に付ける IAM Role:

```text
Role name: cloud-share-backend-dev-role
Policy name: cloud-share-backend-dev-policy
```

policy の方針:

```text
S3 cloud-share-files-dev-test の ListBucket/GetObject/PutObject/DeleteObject
DynamoDB cloud-share-dev-* の DescribeTable/GetItem/PutItem/UpdateItem/DeleteItem/Query/Scan など
ECR pull 用の最小権限
dynamodb:ListTables は追加しない
```

EC2 に Role が付いていることは、以下の AccessDenied から確認済みです。

```text
arn:aws:sts::952409746891:assumed-role/cloud-share-backend-dev-role/i-0c081c23578b921f1
```

`ListTables` は未許可で問題ありません。

## Backend Deploy 方針

今は確認のために EC2 へ repo ごと clone します。

```text
EC2
  cloud_share/
    frontend/
    backend/
    docker-compose...
```

ただし EC2 で起動するのは backend だけです。

```text
clone: frontend + backend
run: backend only
```

将来的な完成形:

```text
GitHub
  |
  v
GitHub Actions
  |
  v
Docker image build
  |
  v
ECR
  |
  v
EC2 docker compose pull
```

最終的に EC2 に置くもの:

```text
/opt/cloud-share/
  docker-compose.yml
  .env
```

EC2 に置かないもの:

```text
frontend source
backend source
node_modules
target
```

## ECR Backend Image Deploy

backend image 用 ECR repository:

```text
Repository name: cloud-share-backend-dev
Repository URI: 952409746891.dkr.ecr.ap-northeast-1.amazonaws.com/cloud-share-backend-dev
Tag: latest
```

ECR 作成はローカル PC から AWS CLI profile `cloud-share` で行います。

```bash
aws ecr create-repository \
  --repository-name cloud-share-backend-dev \
  --image-scanning-configuration scanOnPush=true \
  --encryption-configuration encryptionType=AES256 \
  --profile cloud-share \
  --region ap-northeast-1
```

既に存在する場合は `RepositoryAlreadyExistsException` で問題ありません。
確認:

```bash
aws ecr describe-repositories \
  --repository-names cloud-share-backend-dev \
  --profile cloud-share \
  --region ap-northeast-1 \
  --query "repositories[0].repositoryUri"
```

ローカル PC から build / push:

```bash
cd /Users/nakamurakeisuke/Desktop/cloud_share

aws ecr get-login-password \
  --profile cloud-share \
  --region ap-northeast-1 \
  | docker login \
      --username AWS \
      --password-stdin 952409746891.dkr.ecr.ap-northeast-1.amazonaws.com

docker build \
  -t cloud-share-backend-dev:latest \
  ./backend

docker tag \
  cloud-share-backend-dev:latest \
  952409746891.dkr.ecr.ap-northeast-1.amazonaws.com/cloud-share-backend-dev:latest

docker push \
  952409746891.dkr.ecr.ap-northeast-1.amazonaws.com/cloud-share-backend-dev:latest
```

EC2 側は IAM Role で ECR pull します。
EC2 IAM Role に必要な ECR 権限:

```text
ecr:GetAuthorizationToken            Resource: *
ecr:BatchCheckLayerAvailability      Resource: repository ARN
ecr:GetDownloadUrlForLayer           Resource: repository ARN
ecr:BatchGetImage                    Resource: repository ARN
```

EC2 側で ECR login:

```bash
aws ecr get-login-password \
  --region ap-northeast-1 \
  | docker login \
      --username AWS \
      --password-stdin 952409746891.dkr.ecr.ap-northeast-1.amazonaws.com
```

EC2 用 `.env.aws` には `BACKEND_IMAGE` と secret 値を置きます。
AWS access key は置きません。

```env
BACKEND_IMAGE=952409746891.dkr.ecr.ap-northeast-1.amazonaws.com/cloud-share-backend-dev:latest
SPRING_PROFILES_ACTIVE=aws
AWS_REGION=ap-northeast-1
AWS_SDK_LOAD_CONFIG=true
DYNAMODB_ENDPOINT=
DYNAMODB_TABLE_PREFIX=cloud-share-dev
S3_BUCKET_NAME=cloud-share-files-dev-test
APP_CORS_ALLOWED_ORIGINS=https://d1uawmos7ntf3t.cloudfront.net
```

Stripe / Clerk の secret 系も EC2 側 `.env.aws` に必要です。
この Markdown には値を書きません。

EC2 で ECR image を pull して起動:

```bash
docker compose \
  --env-file .env.aws \
  -f docker-compose.backend.ecr.yml \
  pull

docker compose \
  --env-file .env.aws \
  -f docker-compose.backend.ecr.yml \
  up -d
```

ログ確認:

```bash
docker compose \
  --env-file .env.aws \
  -f docker-compose.backend.ecr.yml \
  logs -f backend
```

health check:

```bash
curl -i http://localhost:8080/api/v1.0/actuator/health
```

## GitHub Actions Backend ECR

backend image の build / push は GitHub Actions に寄せます。

workflow:

```text
.github/workflows/backend-ecr.yml
```

trigger:

```text
workflow_dispatch: 手動実行
push to main: backend/** または workflow 変更時に自動実行
```

GitHub Actions は AWS access key を置かず、OIDC で AWS IAM Role を assume します。

AWS Console で作るもの:

```text
IAM Identity provider:
  Provider URL: https://token.actions.githubusercontent.com
  Audience: sts.amazonaws.com

IAM Role:
  Example name: cloud-share-github-actions-dev-role
```

IAM Role trust policy は GitHub repository に絞ります。
`OWNER/REPO` は実際の GitHub org/user と repository 名に置き換えます。

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Federated": "arn:aws:iam::952409746891:oidc-provider/token.actions.githubusercontent.com"
      },
      "Action": "sts:AssumeRoleWithWebIdentity",
      "Condition": {
        "StringEquals": {
          "token.actions.githubusercontent.com:aud": "sts.amazonaws.com"
        },
        "StringLike": {
          "token.actions.githubusercontent.com:sub": [
            "repo:OWNER/REPO:ref:refs/heads/main",
            "repo:OWNER/REPO:ref:refs/heads/feature/*"
          ]
        }
      }
    }
  ]
}
```

IAM Role permission policy:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": "ecr:GetAuthorizationToken",
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "ecr:BatchCheckLayerAvailability",
        "ecr:CompleteLayerUpload",
        "ecr:DescribeRepositories",
        "ecr:InitiateLayerUpload",
        "ecr:PutImage",
        "ecr:UploadLayerPart"
      ],
      "Resource": "arn:aws:ecr:ap-northeast-1:952409746891:repository/cloud-share-backend-dev"
    }
  ]
}
```

GitHub repository secret:

```text
AWS_GITHUB_ACTIONS_ROLE_ARN=arn:aws:iam::952409746891:role/cloud-share-github-actions-dev-role
```

EC2 deploy まで自動化する場合は、以下の GitHub repository secrets も追加します。

```text
EC2_HOST=<EC2 public IPv4 or public DNS>
EC2_USER=ec2-user
EC2_SSH_KEY=<private key contents>
```

`EC2_SSH_KEY` は `-----BEGIN ... PRIVATE KEY-----` から `-----END ... PRIVATE KEY-----` までをそのまま入れます。
EC2 側には対応する公開鍵が `~/.ssh/authorized_keys` に入っている必要があります。

GitHub Actions 実行後、ECR に以下の tag が push されます。

```text
latest
<commit sha>
```

その後、workflow は EC2 に SSH し、以下を実行します。

```bash
cd ~/cloud_share
git pull origin master
docker compose --env-file .env.backend.aws -f docker-compose.backend.ecr.yml up -d --pull always
```

## Backend 起動の次ステップ

まずは EC2 上で repo を clone して backend の疎通確認を行います。

```bash
cd ~
git clone <YOUR_GITHUB_REPO_URL> cloud_share
cd cloud_share
```

EC2 用 `.env.aws` を作ります。
AWS access key は書きません。

最低限の方向性:

```env
SPRING_PROFILES_ACTIVE=aws
AWS_REGION=ap-northeast-1
AWS_SDK_LOAD_CONFIG=true
DYNAMODB_ENDPOINT=
DYNAMODB_TABLE_PREFIX=cloud-share-dev
S3_BUCKET_NAME=cloud-share-files-dev-test
APP_CORS_ALLOWED_ORIGINS=https://d1uawmos7ntf3t.cloudfront.net
```

Stripe / Clerk の secret 系は EC2 側に必要です。
ただし、この Markdown には値を書きません。

起動確認:

```bash
docker compose --env-file .env.aws -f docker-compose.aws.yml up backend --build
```

health check:

```bash
curl -i http://localhost:8080/api/v1.0/actuator/health
```

Security Group で 8080 を自分の IP にだけ開けている場合は、PC 側からも確認できます。

```bash
curl -i http://<EC2_PUBLIC_IPV4>:8080/api/v1.0/actuator/health
```

## CloudFront API Origin の次ステップ

backend が EC2 で動いたら、CloudFront に API origin を追加します。

```text
Path pattern: /api/v1.0/*
Origin: EC2 backend
```

その後、frontend は今のまま相対パスで API を呼びます。

```text
/api/v1.0/files/my
/api/v1.0/payments/checkout-sessions
```

## Stripe の次ステップ

backend の公開 URL が決まったら、Stripe の URL を CloudFront URL に合わせます。

```env
STRIPE_CHECKOUT_SUCCESS_URL=https://d1uawmos7ntf3t.cloudfront.net/subscription/success?session_id={CHECKOUT_SESSION_ID}
STRIPE_CHECKOUT_CANCEL_URL=https://d1uawmos7ntf3t.cloudfront.net/subscription
```

Stripe webhook URL も backend の公開経路に合わせます。

```text
https://d1uawmos7ntf3t.cloudfront.net/api/v1.0/stripe/webhook
```

実際の webhook path は backend controller の mapping に合わせて最終確認します。

## 完了済み

```text
[x] S3 file bucket が AWS 上にある
[x] DynamoDB tables が AWS 上にある
[x] frontend dist を S3 に upload
[x] CloudFront distribution 作成
[x] OAC + S3 bucket policy 設定
[x] Default root object を index.html に設定
[x] SPA routing 用 403/404 error response 設定
[x] CloudFront URL で frontend 表示確認
[x] EC2 作成
[x] EC2 SSH 接続
[x] EC2 Docker install
[x] EC2 IAM Role 付与
[x] dynamodb:ListTables は追加しない方針で確定
```

## 次にやること

```text
[ ] EC2 に repo clone
[ ] EC2 用 .env.aws 作成
[ ] backend container を EC2 で起動
[ ] localhost:8080 の health check
[ ] PC から EC2:8080 の health check
[ ] CloudFront に /api/v1.0/* behavior を追加
[ ] Stripe / Clerk の URL を CloudFront に合わせる
[ ] ECR 作成
[ ] backend image を ECR に push
[ ] EC2 で ECR image を pull して起動
[ ] GitHub Actions で backend image build/push
[ ] GitHub Actions で frontend S3 deploy
```
