import DashboardLayout from '@/layout/DashboardLayout';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';

const UploadPage = () => {
  return (
    <DashboardLayout
      title="アップロード"
      description="Cloud Share に新しいファイルを追加します。"
    >
      <Card className="min-h-[260px]">
        <CardHeader>
          <CardTitle>アップロード</CardTitle>
          <CardDescription>
            アップロードフォームやドラッグアンドドロップ領域を配置できます。
          </CardDescription>
        </CardHeader>
        <CardContent className="text-sm text-muted-foreground">
          ここからアップロード UI を組み込めます。
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default UploadPage;
