import { useAuth, useUser } from '@clerk/react';
import { useState } from 'react';
import axios from 'axios';
import toast from 'react-hot-toast';

import DashboardLayout from '@/layout/DashboardLayout';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import apiEndpoints from '@/util/apiEndpoint';

const getInitials = (name?: string | null) => {
  if (!name) {
    return 'CS';
  }

  return name
    .split(' ')
    .map((part) => part[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();
};

const UserAccount = () => {
  const [deleting, setDeleting] = useState(false);
  const {getToken, signOut} = useAuth();
  const { user } = useUser();

  const handleDeleteAccount = async () => {
    if (!user || deleting) {
      return;
    }

    const confirmed = window.confirm(
      'アカウントを削除しますか？\n\nテストアカウントの場合は削除しないでください。\nファイルもすべて削除されます。\nこの操作は取り消せません。',
    );

    if (!confirmed) {
      return;
    }

    setDeleting(true);
    try {
      const token = await getToken();
      if (!token) {
        throw new Error('Authentication token is not ready');
      }

      await axios.delete(apiEndpoints.DELETE_ACCOUNT, {
        headers: { Authorization: `Bearer ${token}` },
      });
      await signOut({ redirectUrl: '/' });
    } catch (error) {
      console.error('Failed to delete account:', error);
      toast.error('アカウント削除に失敗しました。時間をおいて再度お試しください。');
    } finally {
      setDeleting(false);
    }
  };

  return (
    <DashboardLayout
      title="アカウント"
      description="サインイン中ユーザーのプロフィールと設定情報です。"
    >
      <Card>
        <CardHeader>
          <CardTitle>アカウント</CardTitle>
          <CardDescription>
            アカウント情報を確認できます。
          </CardDescription>
        </CardHeader>
        <CardContent className="flex flex-col gap-4 sm:flex-row sm:items-center">
          <Avatar size="lg">
            <AvatarImage src={user?.imageUrl} alt={user?.fullName ?? 'User'} />
            <AvatarFallback>{getInitials(user?.fullName)}</AvatarFallback>
          </Avatar>
          <div className="space-y-1">
            <p className="text-base font-semibold">
              {user?.fullName ?? 'Cloud Share User'}
            </p>
            <p className="text-sm text-muted-foreground">
              {user?.primaryEmailAddress?.emailAddress}
            </p>
            <p className="text-sm text-muted-foreground">
              ユーザーID: {user?.id ?? '未取得'}
            </p>
            <div className="mt-5">
            <Button variant="outline" className='py-3 px-5' size="sm" onClick={() => signOut({ redirectUrl: '/' })}>
              サインアウト
            </Button>
            </div>
            <div className="mt-3 space-y-2">
              <Button
                variant="outline"
                className="border-destructive px-5 py-3 text-destructive hover:bg-destructive/10 hover:text-destructive"
                size="sm"
                onClick={handleDeleteAccount}
                disabled={!user || deleting}
              >
                {deleting ? '削除中...' : 'アカウント削除'}
              </Button>
              <p className="text-sm text-destructive">
                テストアカウントの場合は削除しないでください。ファイルもすべて削除されます。
              </p>
            </div>
          </div>
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default UserAccount;
