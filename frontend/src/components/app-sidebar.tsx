'use client';

import { useUser } from '@clerk/react';
import {
  CreditCard,
  FolderOpen,
  LayoutDashboard,
  ReceiptText,
  Upload,
  UserCircle2,
} from 'lucide-react';
import { Link, useLocation } from 'react-router-dom';

import { CloudShareLogo } from '@/components/cloud-share-logo';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarGroupContent,
  SidebarGroupLabel,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
  SidebarRail,
} from '@/components/ui/sidebar';

type NavigationItem = {
  title: string;
  url: string;
  icon: typeof LayoutDashboard;
  exact?: boolean;
};

const navigationItems: NavigationItem[] = [
  {
    title: 'ダッシュボード',
    url: '/dashboard',
    icon: LayoutDashboard,
    exact: true,
  },
  {
    title: 'アップロード',
    url: '/upload',
    icon: Upload,
  },
  {
    title: 'マイファイル',
    url: '/myfile',
    icon: FolderOpen,
  },
  {
    title: 'サブスクリプション',
    url: '/subscription',
    icon: CreditCard,
  },
  {
    title: '取引履歴',
    url: '/transaction',
    icon: ReceiptText,
  },
  {
    title: 'アカウント',
    url: '/useraccount',
    icon: UserCircle2,
  },
];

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

export function AppSidebar({ ...props }: React.ComponentProps<typeof Sidebar>) {
  const location = useLocation();
  const { user } = useUser();

  return (
    <Sidebar collapsible="icon" {...props}>
      <SidebarHeader>
        <SidebarMenu>
          <SidebarMenuItem>
            <SidebarMenuButton asChild size="lg">
              <Link to="/dashboard">
                <div className="flex aspect-square size-8 items-center justify-center rounded-lg">
                  <CloudShareLogo className="size-4 text-brand" />
                </div>
                <div className="grid flex-1 text-left text-sm leading-tight">
                  <span className="truncate font-semibold">Cloud Share</span>
                  <span className="truncate text-xs text-muted-foreground">
                    ワークスペース
                  </span>
                </div>
              </Link>
            </SidebarMenuButton>
          </SidebarMenuItem>
        </SidebarMenu>
      </SidebarHeader>
      <SidebarContent>
        <SidebarGroup>
          <SidebarGroupLabel>メニュー</SidebarGroupLabel>
          <SidebarGroupContent>
            <SidebarMenu>
              {navigationItems.map((item) => {
                const isActive = item.exact
                  ? location.pathname === item.url
                  : location.pathname.startsWith(item.url);
                const Icon = item.icon;

                return (
                  <SidebarMenuItem key={item.title}>
                    <SidebarMenuButton
                      asChild
                      isActive={isActive}
                      tooltip={item.title}
                    >
                      <Link to={item.url}>
                        <Icon className="size-4" />
                        <span>{item.title}</span>
                      </Link>
                    </SidebarMenuButton>
                  </SidebarMenuItem>
                );
              })}
            </SidebarMenu>
          </SidebarGroupContent>
        </SidebarGroup>
      </SidebarContent>
      <SidebarFooter>
        <SidebarMenu>
          <SidebarMenuItem>
            <SidebarMenuButton
              asChild
              size="lg"
              isActive={location.pathname.startsWith('/useraccount')}
              tooltip="アカウント"
            >
              <Link to="/useraccount">
                <Avatar className="size-8">
                  <AvatarImage
                    src={user?.imageUrl}
                    alt={user?.fullName ?? 'User'}
                  />
                  <AvatarFallback>{getInitials(user?.fullName)}</AvatarFallback>
                </Avatar>
                <div className="grid flex-1 text-left text-sm leading-tight">
                  <span className="truncate font-medium">
                    {user?.fullName ?? 'Cloud Share User'}
                  </span>
                  <span className="truncate text-xs text-muted-foreground">
                    {user?.primaryEmailAddress?.emailAddress ??
                      'アカウント設定'}
                  </span>
                </div>
              </Link>
            </SidebarMenuButton>
          </SidebarMenuItem>
        </SidebarMenu>
      </SidebarFooter>
      <SidebarRail />
    </Sidebar>
  );
}
