import { CloudShareLogo } from '@/components/cloud-share-logo';
import { Button } from '@/components/ui/button';
import {
  Card,
  CardAction,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import apiEndpoints from '@/util/apiEndpoint';
import axios from 'axios';
import { Download, FileText, Loader2, Share2 } from 'lucide-react';
import { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { useParams } from 'react-router-dom';

type PublicFile = {
  id: string;
  name: string;
  type: string;
  size: number;
  uploadedAt: string;
};

const formatFileSize = (size: number) => {
  if (size < 1024) {
    return `${size} B`;
  }

  if (size < 1024 * 1024) {
    return `${(size / 1024).toFixed(1)} KB`;
  }

  return `${(size / (1024 * 1024)).toFixed(1)} MB`;
};

const formatDate = (value: string) =>
  new Intl.DateTimeFormat('ja-JP', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(value));

const PublicFileView = () => {
  const [file, setFile] = useState<PublicFile | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const { fileId } = useParams();

  useEffect(() => {
    const getFile = async () => {
      if (!fileId) {
        setError('ファイルIDが見つかりません。');
        setIsLoading(false);
        return;
      }

      setIsLoading(true);
      try {
        const response = await axios.get<PublicFile>(
          apiEndpoints.PUBLIC_FILE(fileId),
        );
        setFile(response.data);
        setError(null);
      } catch (error) {
        setError('ファイルの取得に失敗しました。' + error);
      } finally {
        setIsLoading(false);
      }
    };
    getFile();
  }, [fileId]);

  const handleDownload = async () => {
    if (!fileId || !file) {
      return;
    }

    try {
      const response = await axios.get<Blob>(
        apiEndpoints.PUBLIC_DOWNLOAD_FILE(fileId),
        {
          responseType: 'blob',
        },
      );

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', file!.name);
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
    } catch (error) {
      const message = axios.isAxiosError(error)
        ? error.message
        : error instanceof Error
          ? error.message
          : '不明なエラーが発生しました。';
      console.log(error);
      toast.error(`ダウンロードに失敗しました${message}`);
    }
  };

  const handleShare = async () => {
    try {
      await navigator.clipboard.writeText(window.location.href);
      toast.success('共有リンクをコピーしました。');
    } catch {
      toast.error('共有リンクのコピーに失敗しました。');
    }
  };

  if (isLoading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-muted/40 p-4">
        <Card className="w-full max-w-md">
          <CardContent className="flex min-h-[180px] items-center justify-center text-sm text-muted-foreground">
            <Loader2 className="mr-2 size-4 animate-spin" />
            読み込み中
          </CardContent>
        </Card>
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-muted/40 p-4">
        <Card className="w-full max-w-md">
          <CardHeader>
            <CardTitle>ファイルを表示できません</CardTitle>
            <CardDescription>{error}</CardDescription>
          </CardHeader>
        </Card>
      </div>
    );
  }

  if (!file) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-muted/40 p-4">
        <Card className="w-full max-w-md">
          <CardHeader>
            <CardTitle>ファイルが見つかりません</CardTitle>
            <CardDescription>
              共有リンクが無効か、ファイルが非公開になっています。
            </CardDescription>
          </CardHeader>
        </Card>
      </div>
    );
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-muted/40 p-4">
      <Card className="w-full max-w-xl">
        <CardHeader>
          <div className="flex items-center gap-3">
            <div className="flex size-11 items-center justify-center rounded-xl bg-brand-muted text-brand">
              <CloudShareLogo className="size-5 text-brand" />
            </div>
            <div className="min-w-0">
              <CardTitle className="truncate text-xl">{file.name}</CardTitle>
              <CardDescription>Cloud Share の公開ファイル</CardDescription>
            </div>
          </div>
          <CardAction>
            <div className="flex size-10 items-center justify-center rounded-lg bg-muted text-muted-foreground">
              <FileText className="size-5" />
            </div>
          </CardAction>
        </CardHeader>
        <CardContent>
          <dl className="grid gap-3 rounded-lg bg-muted/60 p-4 text-sm">
            <div className="flex items-center justify-between gap-4">
              <dt className="text-muted-foreground">ファイル形式</dt>
              <dd className="font-medium text-foreground">
                {file.type || '不明'}
              </dd>
            </div>
            <div className="flex items-center justify-between gap-4">
              <dt className="text-muted-foreground">サイズ</dt>
              <dd className="font-medium text-foreground">
                {formatFileSize(file.size)}
              </dd>
            </div>
            <div className="flex items-center justify-between gap-4">
              <dt className="text-muted-foreground">アップロード日時</dt>
              <dd className="font-medium text-foreground">
                {formatDate(file.uploadedAt)}
              </dd>
            </div>
          </dl>
        </CardContent>
        <CardFooter className="flex flex-col gap-3">
          <Button className="w-full bg-brand hover:bg-brand-hover" onClick={handleDownload}>
            <Download className="mr-2 size-4" />
            ダウンロード
          </Button>
          <Button className="w-full" variant="outline" onClick={handleShare}>
            <Share2 className="mr-2 size-4" />
            リンクをコピー
          </Button>
        </CardFooter>
      </Card>
    </div>
  );
};

export default PublicFileView;
