import DashboardLayout from '@/layout/DashboardLayout';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';

const Transaction = () => {
  return (
    <DashboardLayout
      title="取引履歴"
      description="支払い履歴や利用に関する記録を確認できます。"
    >
      <Card className="min-h-[260px]">
        <CardHeader>
          <CardTitle>取引履歴</CardTitle>
          <CardDescription>
            決済履歴、請求書、利用ログなどを配置できます。
          </CardDescription>
        </CardHeader>
        <CardContent className="text-sm text-muted-foreground">
          今後ここに請求データや決済記録を接続できます。
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default Transaction;
