import { useAuth, useUser } from '@clerk/react';
import axios from 'axios';
import { ArrowUpRight, FileIcon, AlertCircle } from 'lucide-react';
import { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { useNavigate } from 'react-router-dom';

import DashboardLayout from '@/layout/DashboardLayout';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import {
  Card,
  CardAction,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { useUserCredit } from '@/hooks/useUserCredit';
import apiEndpoints from '@/util/apiEndpoint';
import UploadBox from '@/components/UploadBox';
import type { FileMetaData, PaymentHistory } from '@/types/api';
import { extractArrayData } from '@/util/extractArrayData';
import {
  formatAmount,
  formatDate,
  formatFileSize,
  statusVariant,
} from '@/util/formatters';

export default function Dashboard() {
  const [files, setFiles] = useState<FileMetaData[]>([]);
  const [selectedFiles, setSelectedFiles] = useState<File[]>([]);
  const [payments, setPayments] = useState<PaymentHistory[]>([]);
  const [uploading, setUploading] = useState(false);
  const [message, setMessage] = useState('');
  const [messageType, setMessageType] = useState<
    'success' | 'error' | 'info' | ''
  >('');
  const { getToken, isLoaded, isSignedIn } = useAuth();
  const { user } = useUser();
  const { credits, fetchUserCredits, setCredits } = useUserCredit();
  const navigate = useNavigate();
  const MAX_FILES = 5;

  useEffect(() => {
    const fetchDashboardData = async () => {
      if (!isLoaded || !isSignedIn || !user) return;

      try {
        const token = await getToken();
        if (!token) return;

        const headers = { Authorization: `Bearer ${token}` };
        const email = user.primaryEmailAddress?.emailAddress;
        if (!email) return;

        await axios.post(
          apiEndpoints.REGISTER_PROFILE,
          {
            clerkId: user.id,
            email,
            firstName: user.firstName || user.username || email.split('@')[0],
            lastName: user.lastName || 'User',
            photoUrl: user.imageUrl,
          },
          { headers },
        );

        const [filesResponse, paymentsResponse] = await Promise.all([
          axios.get<FileMetaData[]>(apiEndpoints.FETCH_FILES, { headers }),
          axios.get<PaymentHistory[]>(apiEndpoints.PAYMENT_HISTORY, {
            headers,
          }),
          fetchUserCredits(),
        ]);

        const nextFiles = extractArrayData<FileMetaData>(filesResponse.data, [
          'files',
          'data',
        ]);
        const nextPayments = extractArrayData<PaymentHistory>(
          paymentsResponse.data,
          ['payments', 'data'],
        );

        if (!Array.isArray(filesResponse.data)) {
          console.error('Unexpected files response shape:', filesResponse.data);
        }

        if (!Array.isArray(paymentsResponse.data)) {
          console.error(
            'Unexpected payments response shape:',
            paymentsResponse.data,
          );
        }

        setFiles(nextFiles);
        setPayments(nextPayments);
      } catch (error) {
        console.error('Failed to fetch dashboard data:', error);
        toast.error('ダッシュボード情報の取得に失敗しました。');
      }
    };

    fetchDashboardData();
  }, [fetchUserCredits, getToken, isLoaded, isSignedIn, user]);

  const handleFileChange = (newFiles: File[]) => {
    if (selectedFiles.length + newFiles.length > MAX_FILES) {
      setMessage(`最大${MAX_FILES}ファイルまでアップロードできます。`);
      setMessageType('error');
      return;
    }

    setSelectedFiles((prevFiles) => [...prevFiles, ...newFiles]);
    setMessage('');
    setMessageType('');
  };

  const handleRemoveFile = (index: number) => {
    setSelectedFiles((prevFiles) => prevFiles.filter((_, i) => i !== index));
    setMessage('');
    setMessageType('');
  };

  const handleUpload = async () => {
    if (selectedFiles.length === 0) {
      setMessage('アップロードするファイルを選択してください。');
      setMessageType('error');
      return;
    }

    if (selectedFiles.length > MAX_FILES) {
      setMessage(`最大${MAX_FILES}ファイルまでアップロードできます。`);
      setMessageType('error');
      return;
    }

    setUploading(true);
    setMessageType('info');
    setMessage('アップロード中...');

    const formData = new FormData();
    selectedFiles.forEach((file) => {
      formData.append('files', file);
    });

    try {
      const token = await getToken();
      if (!token) {
        throw new Error('Authentication token is not ready');
      }

      const response = await axios.post(apiEndpoints.UPLOAD_FILE, formData, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      if (response.data && response.data.remainingCredits !== undefined) {
        setCredits(response.data.remainingCredits);
      }

      const filesResponse = await axios.get<FileMetaData[]>(
        apiEndpoints.FETCH_FILES,
        {
          headers: { Authorization: `Bearer ${token}` },
        },
      );

      const nextFiles = extractArrayData<FileMetaData>(filesResponse.data, [
        'files',
        'data',
      ]);

      if (!Array.isArray(filesResponse.data)) {
        console.error('Unexpected files response shape:', filesResponse.data);
      }

      setFiles(nextFiles);
      setSelectedFiles([]);
      setMessage('ファイルが正常にアップロードされました。');
      setMessageType('success');
    } catch (error) {
      console.error('Upload error:', error);
      toast.error('アップロードに失敗しました。');
      const errorMessage = axios.isAxiosError<{ message?: string }>(error)
        ? error.response?.data?.message
        : undefined;
      setMessage(errorMessage || 'アップロードに失敗しました。');
      setMessageType('error');
    } finally {
      setUploading(false);
    }
  };

  const isUploadDisabled =
    selectedFiles.length === 0 ||
    selectedFiles.length > MAX_FILES ||
    credits <= 0 ||
    selectedFiles.length > credits;

  const recentFiles = files.slice(0, 5);
  const recentPayments = payments.slice(0, 5);

  return (
    <DashboardLayout
      title="ダッシュボード"
      description="ファイル管理、クレジット、取引履歴をまとめて確認できます。"
    >
      <Card>
        <CardHeader>
          <CardTitle>アップロード</CardTitle>
          <CardDescription>
            ダッシュボードからすぐに新しいファイルを追加できます。
          </CardDescription>
        </CardHeader>
        <CardContent>
          {message && (
            <div
              className={`mb-4 flex items-center gap-2 rounded p-3 text-sm ${
                messageType === 'success'
                  ? 'bg-green-100 text-green-800'
                  : messageType === 'info'
                    ? 'bg-blue-100 text-blue-800'
                    : 'bg-red-100 text-red-800'
              }`}
            >
              {messageType === 'error' && <AlertCircle size={18} />}
              {message}
            </div>
          )}
          <UploadBox
            files={selectedFiles}
            onFileChange={handleFileChange}
            onRemoveFile={handleRemoveFile}
            onUpload={handleUpload}
            uploading={uploading}
            isUploadDisabled={isUploadDisabled}
            remainingCredits={credits}
          />
        </CardContent>
      </Card>

      <div className="grid gap-4 xl:grid-cols-2">
        <Card className="min-h-[360px]">
          <CardHeader>
            <div>
              <CardTitle>現在のファイル</CardTitle>
              <CardDescription>
                最近アップロードしたファイルを表示します。
              </CardDescription>
            </div>
            <CardAction>
              <Button
                size="sm"
                variant="ghost"
                onClick={() => navigate('/myfiles')}
              >
                <ArrowUpRight className="size-4" />
              </Button>
            </CardAction>
          </CardHeader>
          <CardContent>
            {recentFiles.length === 0 ? (
              <div className="flex min-h-[220px] flex-col items-center justify-center gap-3 text-sm text-muted-foreground">
                <FileIcon className="size-10 text-brand" />
                ファイルがまだありません。
              </div>
            ) : (
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>名前</TableHead>
                    <TableHead className="text-right">サイズ</TableHead>
                    <TableHead>状態</TableHead>
                    <TableHead>日時</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {recentFiles.map((file) => (
                    <TableRow key={file.id}>
                      <TableCell className="max-w-[240px] truncate font-medium">
                        {file.name}
                      </TableCell>
                      <TableCell className="text-right">
                        {formatFileSize(file.size)}
                      </TableCell>
                      <TableCell>
                        <Badge variant={file.isPublic ? 'default' : 'outline'}>
                          {file.isPublic ? 'Public' : 'Private'}
                        </Badge>
                      </TableCell>
                      <TableCell>{formatDate(file.uploadedAt)}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            )}
          </CardContent>
        </Card>

        <Card className="min-h-[360px]">
          <CardHeader>
            <div>
              <CardTitle>取引履歴</CardTitle>
              <CardDescription>
                最近のクレジット購入履歴を表示します。
              </CardDescription>
            </div>
            <CardAction>
              <Button
                size="sm"
                variant="ghost"
                onClick={() => navigate('/transaction')}
              >
                <ArrowUpRight className="size-4" />
              </Button>
            </CardAction>
          </CardHeader>
          <CardContent>
            {recentPayments.length === 0 ? (
              <div className="flex min-h-[220px] items-center justify-center text-sm text-muted-foreground">
                まだ取引履歴はありません。
              </div>
            ) : (
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>日時</TableHead>
                    <TableHead>プラン</TableHead>
                    <TableHead className="text-right">金額</TableHead>
                    <TableHead>状態</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {recentPayments.map((payment) => (
                    <TableRow key={payment.orderId}>
                      <TableCell>
                        {formatDate(payment.transactionDate)}
                      </TableCell>
                      <TableCell className="capitalize">
                        {payment.planId}
                      </TableCell>
                      <TableCell className="text-right">
                        {formatAmount(payment.amount, payment.currency)}
                      </TableCell>
                      <TableCell>
                        <Badge variant={statusVariant(payment.status)}>
                          {payment.status}
                        </Badge>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            )}
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}
