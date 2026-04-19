
import { Copy } from 'lucide-react';
import {
  DialogTrigger,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogDescription,
  DialogFooter,
  DialogClose,
  Dialog,
} from './ui/dialog';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';

type ShareDialogProps = {
  title: string;
  description: string;
  link: string;
  openShareModel:() => void;

};

const ShareDialog = ({ title, description, link ,openShareModel }: ShareDialogProps) => {
  return (
    <Dialog>
      <DialogTrigger asChild>
        <button onClick={openShareModel}
        className="flex items-center gap-2 cursor-pointer group text-brand-icon-secondary">
          <Copy size={16} />
          <span className="group-hover:underline">Share Link</span>
        </button>
      </DialogTrigger>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <DialogTitle>{title}</DialogTitle>
          <DialogDescription>{description}</DialogDescription>
        </DialogHeader>
        <div className="flex items-center gap-2">
          <div className="grid flex-1 gap-2">
            <Label htmlFor="link" className="sr-only">
              Link
            </Label>
            <Input id="link" defaultValue={link} readOnly />
          </div>
        </div>
        <DialogFooter className="sm:justify-start">
          <DialogClose asChild>
            <Button type="button">Close</Button>
          </DialogClose>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
};

export default ShareDialog;
