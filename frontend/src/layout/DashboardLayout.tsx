import { CreditCard } from 'lucide-react';
import { useEffect, type ReactNode } from 'react';

import { AppSidebar } from '@/components/app-sidebar';
import { CloudShareLogo } from '@/components/cloud-share-logo';
import { ModeToggle } from '@/components/mode-toggle';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import {
  SidebarInset,
  SidebarProvider,
  SidebarTrigger,
} from '@/components/ui/sidebar';
import { TooltipProvider } from '@/components/ui/tooltip';
import { useUserCredit } from '@/hooks/useUserCredit';

type DashboardLayoutProps = {
  children: ReactNode;
  title: string;
  description?: string;
  actions?: ReactNode;
};

const DashboardLayout = ({
  children,
  title,
  description,
  actions,
}: DashboardLayoutProps) => {
  const { credits, fetchUserCredits } = useUserCredit();

  useEffect(() => {
    fetchUserCredits();
  }, [fetchUserCredits]);

  return (
    <TooltipProvider>
      <SidebarProvider className="h-svh min-h-0 overflow-hidden">
        <AppSidebar />
        <SidebarInset className="h-svh min-h-0 overflow-hidden">
          <header className="flex h-16 shrink-0 items-center gap-2 border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/80">
            <div className="flex w-full items-center gap-2 px-4">
              <SidebarTrigger className="ml-1" />
              <Separator
                orientation="vertical"
                className="mr-2 data-[orientation=vertical]:h-10"
              />
              <div className="flex flex-1 items-center  flex-col gap-4 md:flex-row md:justify-between">
                <div className="flex min-w-0 items-center gap-3">
                  <div className="flex size-10 items-center justify-center rounded-xl bg-brand-muted text-brand">
                    <CloudShareLogo className="size-5 text-brand" />
                  </div>
                  <div className="min-w-0">
                    <p className="truncate text-sm font-semibold">{title}</p>
                    {description ? (
                      <p className="truncate text-xs text-muted-foreground">
                        {description}
                      </p>
                    ) : null}
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <Badge variant="outline" className="h-7 gap-1.5 px-2.5">
                    <CreditCard className="size-3.5" />
                    {`現在のクレジット: ${credits} credits`}
                  </Badge>
                  {actions}
                  <ModeToggle />
                </div>
              </div>
            </div>
          </header>
          <main className="min-h-0 flex-1 overflow-y-auto p-4 pt-4">
            <div className="flex flex-col gap-4">{children}</div>
          </main>
        </SidebarInset>
      </SidebarProvider>
    </TooltipProvider>
  );
};

export default DashboardLayout;
