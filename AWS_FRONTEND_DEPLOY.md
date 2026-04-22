# Cloud Share Frontend AWS Deploy

このメモは、Cloud Share の frontend を AWS に載せるための手順です。

最初のゴールは、frontend だけを AWS の S3 + CloudFront で配信することです。
backend はまだローカル、または後続フェーズで AWS に載せます。

## 方針

frontend は Vite で build した静的ファイルを S3 に置き、CloudFront から HTTPS 配信します。

```text
User
  |
  | HTTPS
  v
CloudFront
  |
  v
S3 private bucket
  |
  v
frontend/dist
```

S3 bucket は public にしません。
CloudFront の Origin Access Control を使って、CloudFront からだけ S3 を読めるようにします。

```text
S3 Block Public Access: all ON
CloudFront OAC: enabled
S3 bucket policy: CloudFront distribution からだけ GetObject 許可
```

## このプロジェクトの前提

AWS CLI profile は `cloud-share` を使います。

```bash
aws sts get-caller-identity --profile cloud-share --region ap-northeast-1
```

frontend 用の S3 bucket は、アップロードファイル用 bucket とは分けます。

```text
frontend deploy bucket: cloud-share-frontend-dev-test
file storage bucket:     cloud-share-files-dev-test
region:                  ap-northeast-1
```

## API URL の考え方

今の frontend は `VITE_API_BASE_URL` を見て API endpoint を作っています。

```text
frontend/src/util/apiEndpoint.ts
```

Docker/Nginx 構成では、`.env.aws` はこの設定です。

```env
VITE_API_BASE_URL=/api/v1.0
```

これは frontend の Nginx が `/api/v1.0` を backend container に proxy する前提です。

S3 + CloudFront では Nginx がいないので、将来的には CloudFront に API 用 origin を追加します。

```text
CloudFront
  |
  +-- default behavior
  |     -> S3 frontend bucket
  |
  +-- /api/v1.0/*
        -> backend origin
```

そのため、frontend の build では `VITE_API_BASE_URL=/api/v1.0` のままにします。

メリット:

```text
CORSを増やしにくい
backend URLをfrontendに直書きしなくて済む
後で独自ドメインにしやすい
CloudFront側でfrontendとAPIをまとめられる
```

## 1. frontend を build する

リポジトリ直下で実行します。

```bash
cd /Users/nakamurakeisuke/Desktop/cloud_share
```

frontend の依存関係を入れます。

```bash
cd frontend
npm ci
```

AWS frontend 用に build します。

```bash
VITE_API_BASE_URL=/api/v1.0 npm run build
```

build 成果物はここにできます。

```text
frontend/dist
```

確認:

```bash
ls dist
```

注意:

`frontend` ディレクトリにいる場合、S3 sync の path は `dist` です。

```bash
aws s3 sync dist s3://cloud-share-frontend-dev-test --delete --profile cloud-share --region ap-northeast-1
```

リポジトリ直下にいる場合、S3 sync の path は `frontend/dist` です。

```bash
aws s3 sync frontend/dist s3://cloud-share-frontend-dev-test --delete --profile cloud-share --region ap-northeast-1
```

## 2. frontend 用 S3 bucket を作る

リポジトリ直下でも `frontend` ディレクトリ内でも実行できます。

```bash
aws s3api create-bucket \
  --bucket cloud-share-frontend-dev-test \
  --region ap-northeast-1 \
  --create-bucket-configuration LocationConstraint=ap-northeast-1 \
  --profile cloud-share
```

すでに作成済みの場合は、`BucketAlreadyOwnedByYou` が出ます。
その場合は次へ進んでOKです。

## 3. S3 bucket を private にする

public access block を有効化します。

```bash
aws s3api put-public-access-block \
  --bucket cloud-share-frontend-dev-test \
  --public-access-block-configuration BlockPublicAcls=true,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true \
  --profile cloud-share
```

確認:

```bash
aws s3api get-public-access-block \
  --bucket cloud-share-frontend-dev-test \
  --profile cloud-share
```

期待値:

```json
{
  "PublicAccessBlockConfiguration": {
    "BlockPublicAcls": true,
    "IgnorePublicAcls": true,
    "BlockPublicPolicy": true,
    "RestrictPublicBuckets": true
  }
}
```

## 4. dist を S3 に upload する

リポジトリ直下で実行する場合:

```bash
cd /Users/nakamurakeisuke/Desktop/cloud_share
aws s3 sync frontend/dist s3://cloud-share-frontend-dev-test \
  --delete \
  --profile cloud-share \
  --region ap-northeast-1
```

`frontend` ディレクトリ内で実行する場合:

```bash
cd /Users/nakamurakeisuke/Desktop/cloud_share/frontend
aws s3 sync dist s3://cloud-share-frontend-dev-test \
  --delete \
  --profile cloud-share \
  --region ap-northeast-1
```

upload 確認:

```bash
aws s3 ls s3://cloud-share-frontend-dev-test \
  --profile cloud-share \
  --region ap-northeast-1
```

`index.html` や `assets/` が見えればOKです。

## 5. CloudFront distribution を作る

最初は AWS Console で作るのが分かりやすいです。

CloudFront で distribution を作成します。

設定:

```text
Origin domain:
cloud-share-frontend-dev-test.s3.ap-northeast-1.amazonaws.com

Origin access:
Origin access control settings

Origin access control:
Create new OAC

Viewer protocol policy:
Redirect HTTP to HTTPS

Allowed HTTP methods:
GET, HEAD

Default root object:
index.html
```

CloudFront 作成後、AWS Console に S3 bucket policy の更新案が出ます。
その policy を `cloud-share-frontend-dev-test` に反映します。

## 6. SPA routing の設定

React Router の `/dashboard` や `/subscription` を直接開くと、S3上にはそのファイルがないため 403 または 404 になります。

CloudFront の Custom error responses で `index.html` に戻します。

```text
Error code: 403
Customize error response: Yes
Response page path: /index.html
HTTP Response code: 200
```

```text
Error code: 404
Customize error response: Yes
Response page path: /index.html
HTTP Response code: 200
```

## 7. CloudFront URL で確認する

CloudFront distribution の domain name を開きます。

例:

```text
https://xxxxxxxxxxxxxx.cloudfront.net
```

確認すること:

```text
Landing page が表示される
リロードしても 403/404 にならない
/dashboard などのSPA routeを直接開いても index.html に戻る
ブラウザDevToolsで静的ファイルが CloudFront から返る
```

## 8. 更新デプロイ

frontend を更新したら、build して S3 sync します。

```bash
cd /Users/nakamurakeisuke/Desktop/cloud_share/frontend
VITE_API_BASE_URL=/api/v1.0 npm run build
aws s3 sync dist s3://cloud-share-frontend-dev-test \
  --delete \
  --profile cloud-share \
  --region ap-northeast-1
```

CloudFront cache をすぐ消したい場合:

```bash
aws cloudfront create-invalidation \
  --distribution-id <distribution-id> \
  --paths "/*" \
  --profile cloud-share
```

通常、頻繁に全消しすると無駄が増えるので、開発初期だけでOKです。

## 9. backend を AWS に載せた後にやること

backend を AWS に載せたら、CloudFront に API behavior を追加します。

```text
Path pattern:
/api/v1.0/*

Origin:
backend endpoint
```

backend 側の CORS も CloudFront URL に合わせます。

```env
APP_CORS_ALLOWED_ORIGINS=https://xxxxxxxxxxxxxx.cloudfront.net
```

Stripe checkout URL も CloudFront URL に合わせます。

```env
STRIPE_CHECKOUT_SUCCESS_URL=https://xxxxxxxxxxxxxx.cloudfront.net/subscription/success?session_id={CHECKOUT_SESSION_ID}
STRIPE_CHECKOUT_CANCEL_URL=https://xxxxxxxxxxxxxx.cloudfront.net/subscription
```

Clerk 側も、必要に応じて allowed origins / redirect URLs に CloudFront URL を追加します。

## よくあるエラー

### frontend/dist does not exist

今いる場所が `frontend` の場合、`frontend/dist` ではなく `dist` を指定します。

```bash
aws s3 sync dist s3://cloud-share-frontend-dev-test --delete --profile cloud-share --region ap-northeast-1
```

リポジトリ直下にいる場合は `frontend/dist` です。

```bash
aws s3 sync frontend/dist s3://cloud-share-frontend-dev-test --delete --profile cloud-share --region ap-northeast-1
```

### AccessDenied

AWS profile が違う、または IAM 権限が不足しています。

```bash
aws sts get-caller-identity --profile cloud-share --region ap-northeast-1
```

S3 bucket の確認:

```bash
aws s3api head-bucket \
  --bucket cloud-share-frontend-dev-test \
  --profile cloud-share \
  --region ap-northeast-1
```

### CloudFront で 403 になる

主な原因:

```text
S3 bucket policy が CloudFront distribution を許可していない
OAC が設定されていない
Default root object が index.html ではない
SPA routing 用の 403/404 custom error response がない
```

### /dashboard を直接開くとエラーになる

SPA routing 用の custom error response が不足しています。

CloudFront で以下を設定します。

```text
403 -> /index.html -> 200
404 -> /index.html -> 200
```

## 最小チェックリスト

```text
[ ] frontend build が成功する
[ ] frontend/dist が存在する
[ ] cloud-share-frontend-dev-test bucket が存在する
[ ] S3 Block Public Access が全部 true
[ ] S3 に index.html と assets が upload されている
[ ] CloudFront distribution が作成されている
[ ] OAC が設定されている
[ ] S3 bucket policy が CloudFront からの GetObject を許可している
[ ] Default root object が index.html
[ ] 403/404 が /index.html に戻る
[ ] CloudFront URL で画面が表示される
```
