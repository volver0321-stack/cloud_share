import { ArrowUpFromLine, X, FileIcon, Loader2 } from 'lucide-react';
import { useRef } from 'react';

type UploadBoxProps = {
  files: File[];
  onFileChange: (files: File[]) => void;
  onUpload: () => void;
  uploading: boolean;
  onRemoveFile: (index: number) => void;
  remainingCredits: number;
  isUploadDisabled: boolean;
};

const UploadBox = ({
  files,
  onFileChange,
  onUpload,
  uploading,
  onRemoveFile,
  remainingCredits,
  isUploadDisabled,
}: UploadBoxProps) => {
  const fileInputRef = useRef<HTMLInputElement>(null);

  const handleDragOver = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    e.stopPropagation();
  };

  const handleDrop = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    e.stopPropagation();

    const droppedFiles = Array.from(e.dataTransfer.files);
    if (droppedFiles.length > 0) {
      onFileChange(droppedFiles);
    }
  };

  const handleBrowseClick = () => {
    fileInputRef.current?.click();
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFiles = e.target.files;
    if (!selectedFiles) return;
    onFileChange(Array.from(selectedFiles));
  };

  const formatFileSize = (bytes: number) => {
    if (bytes < 1024) return bytes + ' B';
    else if (bytes < 1048576) return (bytes / 1024).toFixed(2) + ' KB';
    else return (bytes / 1048576).toFixed(2) + ' MB';
  };

  return (
    <div className="w-full max-w-3xl mx-auto">
      <div className="flex-col items-center justify-between mb-2 sm:flex sm:flex-row">
        <div className="flex items-center gap-2">
          <ArrowUpFromLine className="text-brand-icon" size={20} />
          <h2 className="text-lg font-medium">ファイルをアップロード</h2>
        </div>
        <div className="text-sm text-gray-500">
          残り {remainingCredits} credits
        </div>
      </div>

      <div
        className="border-dashed border-2 border-brand rounded-lg p-8 text-center bg-secondary cursor-pointer hover:border-brand-hover transition-colors"
        onDragOver={handleDragOver}
        onDrop={handleDrop}
        onClick={handleBrowseClick}
      >
        <div className="flex flex-col items-center justify-center">
          <div className="p-3 rounded-full bg-brand-icon/10 mb-4">
            <ArrowUpFromLine size={24} className="text-brand-icon" />
          </div>
          <p className=" mb-1">ここにファイルをドラッグ＆ドロップ</p>
          <p className=" text-sm mb-2">
            またはクリックして選択（残り {remainingCredits} credits）
          </p>
          <input
            ref={fileInputRef}
            type="file"
            multiple
            onChange={handleInputChange}
            className="hidden"
            accept="*/*"
            max={5}
          />
        </div>
      </div>

      {files.length > 0 && (
        <div className="mt-6">
          <h3 className="text-sm font-medium mb-2">
            選択中のファイル ({files.length})
          </h3>
          <div className=" rounded-lg border border-muted overflow-hidden">
            {files.map((file, index) => (
              <div
                key={index}
                className="flex items-center justify-between p-3 border-b last:border-b-0 hover:bg-muted/50"
              >
                <div className="flex items-center gap-3">
                  <FileIcon size={18} className="text-brand" />
                  <div>
                    <p className="text-sm font-medium">{file.name}</p>
                    <p className="text-xs">{formatFileSize(file.size)}</p>
                  </div>
                </div>
                <button
                  onClick={(e) => {
                    e.stopPropagation();
                    onRemoveFile(index);
                  }}
                  className=" hover:text-warning-icon transition-colors"
                  disabled={uploading}
                >
                  <X size={18} />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {files.length > 0 && (
        <div className="mt-4">
          <button
            onClick={onUpload}
            disabled={uploading || isUploadDisabled}
            className="w-full py-3 bg-brand text-brand-foreground rounded-md hover:bg-brand-hover disabled:opacity-50 flex items-center justify-center gap-2 transition-colors"
          >
            {uploading ? (
              <>
                <Loader2 size={18} className="animate-spin" />
                <span>アップロード中...</span>
              </>
            ) : (
              <span>アップロード</span>
            )}
          </button>
        </div>
      )}
    </div>
  );
};

export default UploadBox;
