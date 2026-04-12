import { useUser } from '@clerk/react';

import DashboardLayout from '@/layout/DashboardLayout';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';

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

const Useraccount = () => {
  const { user } = useUser();

  return (
    <DashboardLayout
      title="アカウント"
      description="サインイン中ユーザーのプロフィールと設定情報です。"
    >
      <Card>
        <CardHeader>
          <CardTitle>アカウント</CardTitle>
          <CardDescription>
            shadcn コンポーネントで構成したシンプルなアカウント情報です。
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
          </div>
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default Useraccount;
