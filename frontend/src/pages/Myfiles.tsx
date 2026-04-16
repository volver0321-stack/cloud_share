import DashboardLayout from '@/layout/DashboardLayout';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { useEffect, useEffectEvent, useState } from 'react';
import { useAuth } from '@clerk/react';
import axios from 'axios';
import toast from 'react-hot-toast';
import {
  Copy,
  Download,
  Eye,
  File,
  FileIcon,
  FileText,
  Globe,
  Image,
  Lock,
  Music,
  Trash2,
  Video,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Link, useNavigate } from 'react-router-dom';
import apiEndpoints from '@/util/apiEndpoint';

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
  const { getToken } = useAuth();
  const navigate = useNavigate();

  const fetchFiles = useEffectEvent(async () => {
    try {
      const token = await getToken();
      const response = await axios.get(apiEndpoints.FETCH_FILES, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (response.status === 200) {
        console.log(response.data);
        setFiles(response.data);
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
  });

  const togglePublic = async (fileToUpload: FileMetaData) => {
    try {
      const token = await getToken();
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
      console.log(error);
      toast.error(`トグル失敗しました。${message}`);
    }
  };

  const handleDownload = async (file: FileMetaData) => {
    try {
      const token = await getToken();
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
      console.log(error);
      toast.error(`ダウンロードに失敗しました${message}`);
    }
  };

  useEffect(() => {
    void fetchFiles();
  }, []);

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
                          {file.name}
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
                            <button className="flex items-center gap-2 cursor-pointer group text-brand-icon-secondary">
                              <Copy size={16} />
                              <span className="group-hover:underline">
                                Share Link
                              </span>
                            </button>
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
                          <div className="flex justify-center">
                            <button
                              className="hover:text-warning-icon"
                              title="Delete"
                            >
                              <Trash2 size={18} />
                            </button>
                          </div>
                          <div className="flex justify-center">
                            {file.isPublic ? (
                              <Link
                                to={'/files/${file.id}'}
                                className="hover:text-brand-icon-secondary"
                              >
                                <Eye size={18} />
                              </Link>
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
