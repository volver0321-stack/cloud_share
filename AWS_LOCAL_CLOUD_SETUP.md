# Cloud Share AWS Local Setup

このメモは、別のPCでも同じ方針で開発環境を作れるようにするための手順です。

## 方針

Cloud Share は最初の段階では、アプリ本体はローカルで動かし、AWSリソースだけクラウドを使います。

```text
frontend: local
backend: local
DynamoDB: AWS cloud
S3: AWS cloud
```

ファイル実体はローカルの `upload/` ではなく S3 に保存します。
ただし、既存のAPI構造はなるべく変えず、アップロード、削除、読み込みに関係するサービス層を中心に変更する方針です。

## AWS CLI の確認

AWS CLI が入っているか確認します。

```bash
aws --version
```

コマンドの場所も確認できます。

```bash
which aws
```

注意:

```bash
aws-cli -v
```

では確認できません。AWS CLI の実行コマンド名は `aws` です。

## IAM ユーザー

rootユーザーは普段使わず、IAMユーザーを使います。

推奨:

```text
IAM user: cloud-share-admin
MFA: enabled
```

ローカル開発用には AWS CLI 用のアクセスキーを作成します。
アクセスキー作成時のユースケースは `Command Line Interface (CLI)` を選びます。

アクセスキーとシークレットキーは、チャット、GitHub、`.env`、コード内に貼らないでください。

## AWS CLI profile

このプロジェクトでは `cloud-share` profile を使います。

```bash
aws configure --profile cloud-share
```

入力内容:

```text
AWS Access Key ID: IAMユーザーで作成した Access key ID
AWS Secret Access Key: IAMユーザーで作成した Secret access key
Default region name: ap-northeast-1
Default output format: json
```

確認:

```bash
aws configure list-profiles
```

期待例:

```text
dynamodb-local
cloud-share
```

AWS接続確認:

```bash
aws sts get-caller-identity --profile cloud-share
```

成功すると、AWSアカウントIDとIAMユーザーARNが返ります。

## default profile は使わない

このプロジェクトでは誤操作を避けるため、基本的に `default` profile は使いません。

削除したい場合は、以下のファイルから `[default]` セクションを消します。

```text
~/.aws/credentials
~/.aws/config
```

削除後に確認します。

```bash
aws configure list-profiles
```

## S3 方針

ファイル本体は S3 に保存します。

推奨バケット設定:

```text
Bucket name: cloud-share-files-dev-<aws-account-id>
Region: ap-northeast-1
Block Public Access: all ON
Object Ownership: ACLs disabled
Default encryption: SSE-S3
Versioning: initially OFF
```

S3オブジェクト自体は public にしません。
公開ファイル機能は、S3の公開設定ではなく、DBの `isPublic` を見て backend が許可する形にします。

保存キーの例:

```text
uploads/{clerkId}/{uuid}.{ext}
```

DBの `fileLocation` にはローカルパスではなく、S3 object key を保存する方針です。

例:

```text
uploads/user_xxx/abc-123.pdf
```

## DynamoDB 方針

DynamoDB はローカルではなく AWS cloud を使います。

ローカルDynamoDBを使う場合だけ `DYNAMODB_ENDPOINT` を指定します。
AWS cloud の DynamoDB を使う場合は `DYNAMODB_ENDPOINT` は空にします。

```text
DYNAMODB_ENDPOINT=
DYNAMODB_TABLE_PREFIX=cloud-share-dev
AWS_REGION=ap-northeast-1
```

## ローカル backend 実行時の環境変数

ローカル backend から AWS cloud の DynamoDB と S3 に接続する場合の例です。

```bash
export AWS_PROFILE=cloud-share
export AWS_REGION=ap-northeast-1
export SPRING_PROFILES_ACTIVE=aws
export DYNAMODB_ENDPOINT=
export DYNAMODB_TABLE_PREFIX=cloud-share-dev
export S3_BUCKET_NAME=cloud-share-files-dev-<aws-account-id>
```

## ファイル操作の設計

既存APIはなるべく維持します。

```text
upload:
frontend -> backend /files/upload -> S3 putObject -> DynamoDB metadata save

list:
frontend -> backend /files/my -> DynamoDB metadata read

preview:
frontend -> backend /files/preview/{id} -> authorization check -> S3 getObject -> response

download:
frontend -> backend /files/download/{id} -> authorization check -> S3 getObject -> response

public download:
frontend -> backend /files/public/{id}/download -> isPublic check -> S3 getObject -> response

delete:
frontend -> backend DELETE /files/{id} -> authorization check -> S3 deleteObject -> DynamoDB metadata delete
```

最初は Presigned URL ではなく backend 経由で S3 を読みます。
この方が既存の認可ロジックとAPI構造を大きく変えずに進められます。

大容量ファイルや本番負荷が気になってきたら、後で Presigned URL に切り替えます。

## 主に変更が必要になりそうな場所

コード変更時の候補です。

```text
backend/pom.xml
backend/src/main/resources/application-aws.properties
backend/src/main/java/com/example/backend/config/S3Config.java
backend/src/main/java/com/example/backend/service/S3FileStorageService.java
backend/src/main/java/com/example/backend/service/FileMetaDataService.java
backend/src/main/java/com/example/backend/controller/FileController.java
```

既存の保存処理は `FileMetaDataService` が `upload/` にローカル保存しています。
S3化ではこの保存、削除、読み込み部分を差し替えます。

## 現在の進行度

S3移行の実装は途中です。

完了した項目はこの進行メモから削除して、残タスクだけを残します。

注意:

```text
S3FileStorageService.java
  - @Value("${s3.buket-name}") になっていたら typo
  - 正しくは @Value("${s3.bucket-name}")
```

確認ポイント:

```text
FileMetaDataService.java
  - java.nio.file.Files / Path / Paths / StandardCopyOption の import が残っていたら削除
  - cleanupCopiedFiles ではなく cleanupStoredFiles にする
  - deleteFile が Paths.get(...) のままなら fileStorageService.delete(...) に変える
```

`FileController.java` は編集途中です。

次にやること:

```text
FileController.java
  - FileStorageService を注入する
  - downloadPublic で fileStorageService.load(fileLocation) を使う
  - download で fileStorageService.load(fileLocation) を使う
  - preview で fileStorageService.load(fileLocation) を使う
  - resolveMediaType は Path / Files.probeContentType に依存しない形へ変える
```

その後の流れ:

```text
1. FileController.java の storage 対応を完了する
2. 不要 import を削除する
3. S3FileStorageService.java の s3.bucket-name typo を確認、修正する
4. backend を compile する
5. aws profile で backend を起動する
6. frontend から upload を試す
7. S3バケットに object が作成されたか確認する
8. DynamoDB files table の fileLocation が S3 object key になっているか確認する
9. myfiles / dashboard で一覧取得を確認する
10. preview / download / delete を確認する
11. account delete 時に S3 object と file metadata が消えるか確認する
```

## 進める順番

1. AWS Budgets で課金アラートを作る
2. S3バケットを作る
3. DynamoDBのクラウド側テーブルを作る、または確認する
4. `aws sts get-caller-identity --profile cloud-share` で接続確認する
5. ローカル backend を `SPRING_PROFILES_ACTIVE=aws` で起動する
6. S3対応コードを最小変更で入れる
7. frontend は基本そのまま動作確認する

