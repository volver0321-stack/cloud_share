# Cloud Share

## ■ アプリURL

https://d1uawmos7ntf3t.cloudfront.net/

## ■ Qiita

技術ブログ
https://qiita.com/oooRamooo

## ■ テスト用ログイン情報

| ユーザー | メールアドレス | パスワード |
| ---- | ---- | ---- |
| testuser1 | ramtan.0605+test1@gmail.com | Cloud_share_1234 |
| testuser2 | ramtan.0605+test2@gmail.com | Cloud_share_1234 |

## ■ テスト用カード情報

| 項目 | 入力値 |
| ---- | ---- |
| カード番号 | 4242 4242 4242 4242 |
| その他の項目 | 任意の値で入力可能 |

## ■ サービス概要

Cloud Share は、ファイルをアップロードし、共有リンクを通して他のユーザーに公開・共有できるファイル共有アプリです。

認証には Clerk、決済には Stripe を利用し、AWS 上では frontend を S3 + CloudFront、backend を ALB + ECS on EC2 で構成しています。

## ■ アプリを作ったキッカケ

これまで学習してきた frontend の React、backend の Spring Boot、そして AWS SAA の資格取得で学んだ AWS の知識を活かして、実際に動くアプリを作ってみたいと考えました。

その題材として、React と Spring Boot を組み合わせた Web アプリを作成し、S3、CloudFront、ECS、ECR、DynamoDB などの AWS サービスを自然に組み込めるファイル共有アプリを選びました。

単にアプリを作るだけでなく、frontend / backend / 認証 / 決済 / AWS インフラ / CI/CD までを一通りつなげ、実際に AWS 上で配信できる構成にすることを目的にしています。

## ■ 構成図
![AWS構成図](docs/images/cloud-shre_aws.jpg)

## ■ 構成で意識したこと

- 無料枠・低コストを意識して、backend は ECS on EC2 の最小構成で構築
- frontend は Amazon S3 + Amazon CloudFront で配信
- API は CloudFront → Application Load Balancer → Amazon ECS にルーティング
- ECS は private subnet に配置し、外部から直接アクセス不可
- 外部通信は NAT Gateway 経由（本来コスト高だが、構成理解のため採用）
- データは Amazon DynamoDB と Amazon S3 に保存
- 認証/決済は Clerk / Stripe を利用
- CI/CD は GitHub Actions → ECR → ECS 更新、または S3 sync + CloudFront invalidation で自動化
- 現状は Auto Scaling / 冗長化 / 無停止デプロイは未対応

## ■ アプリ作成で意識したこと

最初から AWS リソースを使って開発を進めるのは難易度が高いと考えたため、ベースとなるアプリ機能はローカル環境で実装しました。

開発初期は、データ保存に MongoDB、アップロードファイルの保存先に backend 配下のローカルディレクトリを利用し、まずはアプリとして必要な機能を動かせる状態にしました。

そのうえで、後から AWS リソースへ移行しやすいように、各層の責任分離を意識して設計しました。具体的には、DB の repository 層だけを変更すれば、service 層や controller 層に影響が出にくい構成にしています。

また、一般的な RDB ではなく DynamoDB を利用した理由は、このアプリでは複雑なテーブル結合を必要とせず、ユーザー ID を起点にファイル情報や利用状況を取得するシンプルなアクセスパターンで完結できると考えたためです。

## ■ 主な機能

### Dashboard

<img src="frontend/src/assets/Dashboard1.png" alt="Dashboard" width="100%">

アップロード済みファイルや利用状況を確認できます。

### File Management

<img src="docs/movie/file_upload1.gif" alt="File Upload" width="100%">

ファイルのアップロード、一覧表示、削除、公開リンク作成ができます。

### Public Share

<img src="docs/images/file_sharelink.png" alt="Public Share" width="100%">

公開設定されたファイルは、共有リンク経由で閲覧できます。

### Payment

<img src="docs/movie/stripe_test.gif" alt="Stripe Payment" width="100%">

Stripe Checkout を利用して決済フローを実装しています。

## ■ 使用技術

### Frontend

- React
- TypeScript
- Vite
- Tailwind CSS
- shadcn/ui
- Clerk React
- axios

### Backend

- Java 17
- Spring Boot
- Spring Security
- Maven
- AWS SDK v2
- Stripe Java SDK
- Svix webhook verification

### Infrastructure

- Amazon S3
- Amazon CloudFront
- Application Load Balancer
- Amazon ECS on EC2
- Amazon ECR
- Amazon DynamoDB
- AWS Systems Manager Parameter Store
- Amazon CloudWatch Logs
- NAT Gateway
- Internet Gateway
- GitHub Actions OIDC

## ■ 苦労したこと・学んだこと

- TypeScript を本格的に触るのが初めてに近かったため、ファイルアップロード機能で扱う File / Blob / FormData の違いや、frontend から backend へファイルを送信する流れの理解に苦労しました。

- また、開発初期は MongoDB とローカルディレクトリ保存で実装していたため、本番環境で DynamoDB と S3 に移行する際に、データの保存形式やファイル保存処理の違いを吸収する必要がありました。

- 通常の API は Clerk の JWT を backend 側で検証し、Stripe や Clerk の webhook は署名検証で安全性を担保するなど、処理の種類によって認証・検証方法を分ける設計も学びになりました。

## ■ 今後の改善点

- 公開リンクで共有しているファイルに閲覧用パスワードを設定できるようにし、より安全にファイル共有できる仕組みに改善する

- 現状は backend の主要な service 層を中心にテストコードを書いているため、controller 層や repository 層、frontend 側のテストも追加する

- 今回は無料枠・低コストを意識した AWS 構成のため、リソース数や冗長化に制限がある。今後は ECS の Auto Scaling、冗長構成、無停止デプロイなど、本番運用を想定した構成に改善する
