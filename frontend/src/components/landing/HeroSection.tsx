import { Button } from '../ui/button';
import { ModeToggle } from '../mode-toggle';
import { assets } from '@/assets/assets';

type HeroSectionProps = {
  isSignedIn: boolean;
  openDashboard: () => void;
  openSignIn: () => void;
  openSignUp: () => void;
};

const HeroSection = ({
  isSignedIn,
  openDashboard,
  openSignIn,
  openSignUp,
}: HeroSectionProps) => {
  return (
    <div className="landing-page-content relative">
      <div className="absolute inset-0 z-0 pointer-events-none bg-linear-to-r from-brand-muted to-brand-muted-end opacity-80 "></div>
      <div className="max-w-7xl mx-auto sm:px-6 lg:px-8 relative z-10">
        <div className="pt-20 pb-16 sm:pt-20 sm:pb-20 lg:pt-32 lg:pb-28">
          <div className="text-center">
            <h1 className="text-4xl tracking-tight font-extrabold text-foreground sm:text-5xl md:text-6xl">
              <span className="block text-foreground">
                Share Files Security with
              </span>
              <span className="block text-brand-soft">Cloud Share</span>
            </h1>
            <p className="mt-3 max-w-md mx-auto text-base text-muted-foreground sm:text-lg md:mt-5 md:text-xl md:max-w-3xl">
              アップロード・管理・共有を安全に。どこにいても、いつでもアクセスできます。
            </p>
            <div className="mt-10 mx-auto flex max-w-sm flex-col items-stretch gap-3 sm:max-w-none sm:flex-row sm:items-center sm:justify-center sm:gap-2">
              {isSignedIn ? (
                <Button
                  onClick={openDashboard}
                  className="w-full sm:w-52 sm:h-20 text-brand-foreground bg-brand hover:bg-brand-hover"
                >
                  ダッシュボードへ
                </Button>
              ) : (
                <>
                  <Button
                    onClick={openSignUp}
                    className="w-full sm:w-40 sm:h-20 text-brand-foreground bg-brand hover:bg-brand-hover"
                  >
                    アカウント作成
                  </Button>
                  <Button onClick={openSignIn} className="w-full sm:w-40 sm:h-20">
                    ログイン
                  </Button>
                </>
              )}
              <div className="flex justify-center sm:block sm:shrink-0">
                <ModeToggle />
              </div>
            </div>
          </div>
        </div>

        <div className="relative">
          <div className="rounded-lg shadow-xl overflow-hidden">
            <img
              src={assets.dashboard}
              alt="cloudshare_dashboard"
              className="w-full h-full object-cover"
            />
          </div>
        </div>
        <div className="mt-8 text-center">
          <p className="mt-4 text-base text-muted-foreground pb-5">
            ファイルはすべて暗号化され、安全に保管されます。
          </p>
        </div>
      </div>
    </div>
  );
};

export default HeroSection;
