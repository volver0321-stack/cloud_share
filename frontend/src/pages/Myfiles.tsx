import DashboardLayout from '@/layout/DashboardLayout';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { useCallback, useEffect, useState } from 'react';
import { useAuth } from '@clerk/react';
import axios from 'axios';
import toast from 'react-hot-toast';
import {
  Download,
  Eye,
  File,
  FileIcon,
  FileText,
  Globe,
  Image,
  Lock,
  Music,
  Video,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { useNavigate } from 'react-router-dom';
import apiEndpoints from '@/util/apiEndpoint';
import DeleteDialog from '@/components/DeleteDialog';
import ShareDialog from '@/components/ShareDialog';
import { extractArrayData } from '@/util/extractArrayData';

const Myfiles = () => {
  type FileMetaData = {
    clerkId: string;
    fileLocation: string;
    id: string;
    isPublic: boolean;
    name: string;
    size: number;
    type: string;
    uploadedAt: Date;
  };

  const getFileIcon = (file: FileMetaData) => {
    const extenstion = file.name.split('.').pop()?.toLowerCase() ?? '';

    if (['jpg', 'jpeg', 'png', 'gif', 'svg', 'webp'].includes(extenstion)) {
      return <Image size={18} className="text-purple-500" />;
    }

    if (['mp4', 'webm', 'mov', 'avi', 'mkv'].includes(extenstion)) {
      return <Video size={18} className="text-blue-500" />;
    }

    if (['mp3', 'wav', 'ogg', 'flac', 'm4a'].includes(extenstion)) {
      return <Music size={18} className="text-green-500" />;
    }

    if (['pdf', 'doc', 'docx', 'txt', 'rtf'].includes(extenstion)) {
      return <FileText size={18} className="text-amber-500" />;
    }

    return <FileIcon size={18} className="text-purple-500" />;
  };

  const [files, setFiles] = useState<FileMetaData[]>([]);
  const { getToken, isLoaded, isSignedIn } = useAuth();
  const navigate = useNavigate();
  const [shareModel, setShareModel] = useState<{
    fileId: string | null;
    link: string | null;
  }>({ fileId: null, link: null });

  // opens the share link model
  const openShareModel = (fileId:string) => {
    const link = `${window.location.origin}/file/${fileId}`;
    setShareModel({ fileId, link });
  };

  const openPublicPreview = (fileId: string) => {
    window.open(`/file/${fileId}`, '_blank', 'noopener,noreferrer');
  };

  const fetchFiles = useCallback(async () => {
    if (!isLoaded || !isSignedIn) return;

    try {
      const token = await getToken();
      if (!token) return;

      const response = await axios.get(apiEndpoints.FETCH_FILES, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (response.status === 200) {
        const nextFiles = extractArrayData<FileMetaData>(response.data, [
          'files',
          'data',
        ]);

        if (!Array.isArray(response.data)) {
          console.error('Unexpected files response shape:', response.data);
        }

        setFiles(nextFiles);
      }
    } catch (error) {
      console.error('Error fetching files:', error);
      const message = axios.isAxiosError(error)
        ? error.message
        : error instanceof Error
          ? error.message
          : '不明なエラーが発生しました。';
      toast.error(`ファイルの取得に失敗しました。${message}`);
    }
  }, [getToken, isLoaded, isSignedIn]);

  const togglePublic = async (fileToUpload: FileMetaData) => {
    try {
      const token = await getToken();
      if (!token) {
        throw new Error('Authentication token is not ready');
      }

      const response = await axios.patch<FileMetaData>(
        apiEndpoints.TOGGLE_FILE(fileToUpload.id),
        {},
        { headers: { Authorization: `Bearer ${token}` } },
      );
      setFiles((prevFiles) =>
        prevFiles.map((file) =>
          file.id === fileToUpload.id
            ? { ...file, isPublic: response.data.isPublic }
            : file,
        ),
      );
    } catch (error) {
      const message = axios.isAxiosError(error)
        ? error.message
        : error instanceof Error
          ? error.message
          : '不明なエラーが発生しました。';
      toast.error(`トグル失敗しました。${message}`);
    }
  };

  const handleDownload = async (file: FileMetaData) => {
    try {
      const token = await getToken();
      if (!token) {
        throw new Error('Authentication token is not ready');
      }

      const response = await axios.get<Blob>(
        apiEndpoints.DOWNLOAD_FILE(file.id),
        {
          headers: { Authorization: `Bearer ${token}` },
          responseType: 'blob',
        },
      );

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', file.name);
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
      toast.error(`ダウンロードに失敗しました${message}`);
    }
  };

  const handleDelete = async (file: FileMetaData) => {
    try {
      const token = await getToken();
      if (!token) {
        throw new Error('Authentication token is not ready');
      }

      const response = await axios.delete(apiEndpoints.DELETE_FILE(file.id), {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.status === 204) {
        setFiles((prevFiles) => prevFiles.filter((f) => f.id !== file.id));
        toast.success('ファイルを削除しました。');
      } else {
        toast.error('ファイルの削除に失敗しました。');
      }
    } catch (error) {
      const message = axios.isAxiosError(error)
        ? error.message
        : error instanceof Error
          ? error.message
          : '不明なエラーが発生しました。';
      toast.error(`ファイルの削除に失敗しました。${message}`);
    }
  };

  const handleOpenInNewTab = async (file: FileMetaData) => {
    const previewTab = window.open('', '_blank');
    if (!previewTab) {
      toast.error(
        '別タブを開けませんでした。ブラウザの設定を確認してください。',
      );
      return;
    }
    previewTab.document.body.textContent = 'Loading...';
    previewTab.opener = null;

    try {
      const token = await getToken();
      if (!token) {
        throw new Error('Authentication token is not ready');
      }

      const response = await axios.get<Blob>(
        apiEndpoints.PREVIEW_FILE(file.id),
        {
          headers: { Authorization: `Bearer ${token}` },
          responseType: 'blob',
        },
      );

      // review-before-edit: use the inline preview API instead of the download response.
      const blob = new Blob([response.data], {
        type: response.headers['content-type'] || file.type,
      });
      const url = window.URL.createObjectURL(blob);
      previewTab.location.href = url;
      previewTab.addEventListener('beforeunload', () => {
        window.URL.revokeObjectURL(url);
      });
    } catch (error) {
      previewTab.close();
      const message = axios.isAxiosError(error)
        ? error.message
        : error instanceof Error
          ? error.message
          : '不明なエラーが発生しました。';
      toast.error(`ファイルを開けませんでした。${message}`);
    }
  };

  useEffect(() => {
    void fetchFiles();
  }, [fetchFiles, isLoaded, isSignedIn]);

  return (
    <DashboardLayout
      title="マイファイル"
      description="ワークスペース内のファイルを確認、管理できます。"
    >
      <Card className="min-h-[260px]">
        <CardHeader>
          <CardTitle>マイファイル {files.length}件</CardTitle>
          <CardDescription>
            ファイル一覧、ファイルの削除、ファイルのシェアなどの管理ができます。
          </CardDescription>
        </CardHeader>
        <CardContent className="text-sm text-muted-foreground flex flex-col items-center justify-center gap-5">
          {files.length === 0 ? (
            <>
              <File size={60} className="text-brand" />
              <h3 className="text-xl font-medium">
                ファイルがアップロードされていません
              </h3>
              <p className="text-center max-w-md mb-6">
                ここではファイルアップロード後にリストを確認することができます
              </p>
              <Button variant="outline" onClick={() => navigate('/upload')}>
                ファイルをアップロードする
              </Button>
            </>
          ) : (
            <div className="w-full overflow-x-auto rounded-lg shadow">
              <table className="min-w-full">
                <thead className="bg-muted">
                  <tr>
                    <th className="text-left py-3 px-4 font-medium text-muted-foreground uppercase text-xs">
                      NAME
                    </th>
                    <th className="text-left py-3 px-4 font-medium text-muted-foreground uppercase text-xs">
                      SIZE
                    </th>
                    <th className="text-left py-3 px-4 font-medium text-muted-foreground uppercase text-xs">
                      UPLOADED
                    </th>
                    <th className="text-left py-3 px-4 font-medium text-muted-foreground uppercase text-xs">
                      SHARING
                    </th>
                    <th className="text-left py-3 px-4 font-medium text-muted-foreground uppercase text-xs">
                      ACTIONS
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-muted">
                  {files.map((file) => (
                    <tr
                      key={file.id}
                      className="hover:bg-muted/50 transition-colors"
                    >
                      <td className="py-3 px-4 font-medium whitespace-nowrap">
                        <div className="flex items-center gap-2">
                          {getFileIcon(file)}
                          <button
                            type="button"
                            className="cursor-pointer text-left hover:text-brand-icon-secondary hover:underline"
                            onClick={() => handleOpenInNewTab(file)}
                          >
                            {file.name}
                          </button>
                        </div>
                      </td>
                      <td className="py-3 px-4 font-medium whitespace-nowrap">
                        {(file.size / 1024).toFixed(1)} KB
                      </td>
                      <td className="py-3 px-4 font-medium ">
                        {new Date(file.uploadedAt).toLocaleDateString()}
                      </td>
                      <td className="py-3 px-4 font-medium whitespace-nowrap">
                        <div className="flex items-center gap-4">
                          <button
                            className="flex items-center gap-2 cursor-pointer group"
                            onClick={() => togglePublic(file)}
                          >
                            {file.isPublic ? (
                              <>
                                <Globe
                                  size={16}
                                  className="text-success-icon"
                                />
                                <span className="group-hover:underline">
                                  Public
                                </span>
                              </>
                            ) : (
                              <>
                                <Lock size={16} className="text-warning-icon" />
                                <span className="group-hover:underline">
                                  Private
                                </span>
                              </>
                            )}
                          </button>
                          {file.isPublic && (
                            <ShareDialog
                              title={'Share link'}
                              description={
                                'このリンクを知っている人は誰でも見ることができます'}
                              link={shareModel.fileId === file.id ? shareModel.link! : ''}
                              openShareModel={()=>openShareModel(file.id)}
                            />
                          )}
                        </div>
                      </td>
                      <td className="py-3 px-4 font-medium whitespace-nowrap">
                        <div className="grid grid-cols-3 gap-4">
                          <div className="flex justify-center">
                            <button
                              title="Download"
                              className="hover:text-success-icon"
                              onClick={() => handleDownload(file)}
                            >
                              <Download size={18} />
                            </button>
                          </div>
                          <DeleteDialog
                            title={'ファイルを削除しますか'}
                            description={`${file.name}を削除しますか？この操作は取り消せません。`}
                            confirmLabel={'削除'}
                            cancelLabel="キャンセル"
                            handleDelete={() => handleDelete(file)}
                          />
                          <div className="flex justify-center">
                            {file.isPublic ? (
                              <button
                                type="button"
                                title="Open in new tab"
                                className="hover:text-brand-icon-secondary"
                                onClick={() => openPublicPreview(file.id)}
                              >
                                <Eye size={18} />
                              </button>
                            ) : (
                              <></>
                            )}
                          </div>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default Myfiles;
