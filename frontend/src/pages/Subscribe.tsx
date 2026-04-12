import DashboardLayout from '@/layout/DashboardLayout';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';

const Subscribe = () => {
  return (
    <DashboardLayout
      title="サブスクリプション"
      description="現在のプランと利用可能なクレジットを確認できます。"
    >
      <Card className="min-h-[260px]">
        <CardHeader>
          <CardTitle>サブスクリプション</CardTitle>
          <CardDescription>
            プラン詳細、アップグレード導線、クレジット情報を配置できます。
          </CardDescription>
        </CardHeader>
        <CardContent className="text-sm text-muted-foreground">
          このエリアは料金カードやプラン操作用の土台です。
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default Subscribe;
