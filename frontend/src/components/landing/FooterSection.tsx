import React from 'react';

const FooterSection = () => {
  return (
    <>
      <div className="relative">
        <div className="absolute inset-0 z-0 pointer-events-none bg-linear-to-r from-brand-muted to-brand-muted-end opacity-80 "></div>
        <div className="max-w-7xl mx-auto py-10 px-4 sm:px-6 lg:px-8 relative z-10">
          <div className="text-center">
            <p className="text-base text-muted-foreground">
              &copy; 2026 Cloud Share. All rights reserved.
            </p>
          </div>
        </div>
      </div>
    </>
  );
};

export default FooterSection;
