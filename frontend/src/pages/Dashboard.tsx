import { CreditCard, Files, HardDriveUpload, ReceiptText } from 'lucide-react';

import DashboardLayout from '@/layout/DashboardLayout';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { useAuth } from '@clerk/react';
import { useEffect } from 'react';

const quickStats = [
  {
    title: 'ダッシュボード',
    description: 'ワークスペース全体の状況を確認できます。',
    value: '12 件',
    icon: Files,
  },
  {
    title: 'アップロード',
    description: '新しいファイルの追加準備ができています。',
    value: '4 件',
    icon: HardDriveUpload,
  },
  {
    title: 'サブスクリプション',
    description: '現在のプランと今月のクレジット状況です。',
    value: 'Pro プラン',
    icon: CreditCard,
  },
  {
    title: '取引履歴',
    description: '最新の請求履歴と利用記録です。',
    value: '18 件',
    icon: ReceiptText,
  },
];

export default function Dashboard() {
  const {getToken} = useAuth();
  useEffect(()=>{
    const displayToken = async()=>{
      const token = await getToken();
      console.log("Current User Token:", token);
    }
    displayToken();
  },[]);

  return (
    <DashboardLayout
      title="ダッシュボード"
      description="ファイル管理、請求確認、アカウント設定をまとめて行えます。"
    >
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        {quickStats.map((item) => {
          const Icon = item.icon;

          return (
            <Card key={item.title}>
              <CardHeader className="flex flex-row items-start justify-between space-y-0">
                <div>
                  <CardTitle>{item.title}</CardTitle>
                  <CardDescription>{item.description}</CardDescription>
                </div>
                <div className="rounded-lg bg-muted p-2">
                  <Icon className="size-4 text-muted-foreground" />
                </div>
              </CardHeader>
              <CardContent>
                <p className="text-2xl font-semibold tracking-tight">{item.value}</p>
              </CardContent>
            </Card>
          );
        })}
      </div>

      <Card className="min-h-[320px]">
        <CardHeader>
          <CardTitle>ワークスペース概要</CardTitle>
          <CardDescription>
            主要なページを shadcn ベースのサイドバーで整理しています。
          </CardDescription>
        </CardHeader>
        <CardContent className="grid gap-3 text-sm text-muted-foreground">
          <p>ダッシュボードでは全体の状況をひと目で確認できます。</p>
          <p>アップロードではファイル追加フローを配置できます。</p>
          <p>マイファイルでは保存済みのデータを管理できます。</p>
          <p>サブスクリプションと取引履歴は請求情報を分けて管理できます。</p>
          <p>アカウントではプロフィールやユーザー設定を扱えます。</p>
        </CardContent>
      </Card>
    </DashboardLayout>
  );
}
