import DashboardLayout from '@/layout/DashboardLayout';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { useState } from 'react';
import { useAuth } from '@clerk/react';
import { AlertCircle } from 'lucide-react';
import UploadBox from '@/components/UploadBox';
import axios from 'axios';
import apiEndpoints from '@/util/apiEndpoint';
import { useUserCredit } from '@/hooks/useUserCredit';
import toast from 'react-hot-toast';

const UploadPage = () => {
  const [files, setFiles] = useState<File[]>([]);
  const [uploading, setUploading] = useState(false);
  const [message, setMessage] = useState('');
  const [messageType, setMessageType] = useState<
    'success' | 'error' | 'info' | ''
  >('');
  const { getToken } = useAuth();
  const { credits, setCredits } = useUserCredit();
  const MAX_FILES = 5;

  const handleFileChange = (newFiles: File[]) => {
    if (files.length + newFiles.length > MAX_FILES) {
      setMessage(`最大${MAX_FILES}ファイルまでアップロードできます。`);
      setMessageType('error');
      return;
    }
    setFiles((prevFiles) => [...prevFiles, ...newFiles]);
    setMessageType('');
    setMessage('');
  };

  const handleRemoveFile = (index: number) => {
    setFiles((prevFiles) => prevFiles.filter((_, i) => i !== index));
    setMessageType('');
    setMessage('');
  };

  const handleUpload = async () => {
    if (files.length === 0) {
      setMessage('アップロードするファイルを選択してください。');
      setMessageType('error');
      return;
    }

    if (files.length > MAX_FILES) {
      setMessage(`最大${MAX_FILES}ファイルまでアップロードできます。`);
      setMessageType('error');
      return;
    }

    setUploading(true);
    setMessageType('info');
    setMessage('アップロード中...');

    const formData = new FormData();
    files.forEach((file) => {
      formData.append('files', file);
    });

    try {
      const token = await getToken();
      const response = await axios.post(apiEndpoints.UPLOAD_FILE, formData, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
      if (response.data && response.data.remainingCredits !== undefined) {
        setCredits(response.data.remainingCredits);
      }
      setMessage('ファイルが正常にアップロードされました。');
      setMessageType('success');
      setFiles([]);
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
    files.length === 0 ||
    files.length > MAX_FILES ||
    credits <= 0 ||
    files.length > credits;
  return (
    <DashboardLayout
      title="アップロード"
      description="Cloud Share に新しいファイルを追加します。"
    >
      <Card className="min-h-[260px]">
        <CardHeader>
          <CardTitle>アップロード</CardTitle>
          <CardDescription>
            ここにファイルをドラッグ＆ドロップするか、クリックして選択してください。
          </CardDescription>
        </CardHeader>
        <CardContent className="text-sm text-muted-foreground">
          {message && (
            <div
              className={`mb-4 flex items-center gap-2 p-3 rounded ${
                messageType === 'success'
                  ? 'bg-green-100 text-green-800'
                  : 'bg-red-100 text-red-800'
              }`}
            >
              {messageType === 'error' && <AlertCircle size={18} />}
              {message}
            </div>
          )}
          <UploadBox
            files={files}
            onFileChange={handleFileChange}
            onRemoveFile={handleRemoveFile}
            onUpload={handleUpload}
            uploading={uploading}
            isUploadDisabled={isUploadDisabled}
            remainingCredits={credits}
          />
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default UploadPage;
