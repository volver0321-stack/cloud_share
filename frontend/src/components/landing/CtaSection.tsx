import React from 'react';
import { Button } from '../ui/button';

type CtaSectionProps = {
  isSignedIn: boolean;
  openDashboard: () => void;
  openSignUp: () => void;
};

const CtaSection = ({
  isSignedIn,
  openDashboard,
  openSignUp,
}: CtaSectionProps) => {
  return (
    <>
      <div className="py-15 bg-brand">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 lg:flex lg:items-center lg:justify-between">
          <h2 className="text-3xl font-extrabold  sm:text-4xl">
            <span className="block text-primary-foreground/55">
              今すぐ始めましょう!
            </span>
            <span className="block text-brand-foreground">
              Cloud Shareを無料でお試しください!
            </span>
          </h2>
          <div className="mt-8 flex lg:mt-0 lg:flex-shrink-0">
            <Button
              onClick={isSignedIn ? openDashboard : openSignUp}
              className="w-full sm:w-40 sm:h-20 text-brand bg-brand-foreground hover:bg-brand-foreground/55"
            >
              {isSignedIn ? 'ダッシュボードへ' : 'アカウント作成'}
            </Button>
          </div>
        </div>
      </div>
    </>
  );
};

export default CtaSection;