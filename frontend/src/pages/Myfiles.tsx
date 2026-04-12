import DashboardLayout from '@/layout/DashboardLayout';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';

const Myfiles = () => {
  return (
    <DashboardLayout
      title="マイファイル"
      description="ワークスペース内のファイルを確認、管理できます。"
    >
      <Card className="min-h-[260px]">
        <CardHeader>
          <CardTitle>マイファイル</CardTitle>
          <CardDescription>
            ファイル一覧、絞り込み、詳細パネルなどを配置できます。
          </CardDescription>
        </CardHeader>
        <CardContent className="text-sm text-muted-foreground">
          保存済みファイルをテーブルやカードで表示する想定です。
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default Myfiles;
