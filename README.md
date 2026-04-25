# Cloud Share

![AWS構成図](docs/images/cloud-shre_aws.jpg)

## ■ アプリURL

https://d1uawmos7ntf3t.cloudfront.net/

## ■ サービス概要

Cloud Share は、ファイルをアップロードし、共有リンクを通して他のユーザーに公開・共有できるファイル共有アプリです。

認証には Clerk、決済には Stripe を利用し、AWS 上では frontend を S3 + CloudFront、backend を ALB + ECS on EC2 で構成しています。

## ■ アプリを作ったキッカケ

AWS SAA の資格を取得したことをきっかけに、学んだ AWS サービスをできるだけ実際に使ってみたいと考えました。

その題材として、S3、CloudFront、ECS、ECR、DynamoDB などを自然に組み合わせやすいファイル共有アプリを作成しました。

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

## ■ 主な機能

| Dashboard | File Management |
| ---- | ---- |
| ![Dashboard](frontend/src/assets/Dashboard1.png) | 画像準備中 |
| アップロード済みファイルや利用状況を確認できます。 | ファイルのアップロード、一覧表示、削除、公開リンク作成ができます。 |

| Public Share | Payment |
| ---- | ---- |
| 画像準備中 | 画像準備中 |
| 公開設定されたファイルは、共有リンク経由で閲覧できます。 | Stripe Checkout を利用して決済フローを実装しています。 |

## ■ 使用技術

### Frontend

- React
- TypeScript
- Vite
- Tailwind CSS
- shadcn/ui
- Clerk React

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
