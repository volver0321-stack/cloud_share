import { features, pricingPlans } from '@/assets/data';
import CtaSection from '@/components/landing/CtaSection';
import FeaturesSection from '@/components/landing/FeaturesSection';
import FooterSection from '@/components/landing/FooterSection';
import HeroSection from '@/components/landing/HeroSection';
import PricingSection from '@/components/landing/PricingSection';
import { useClerk, useUser } from '@clerk/react';
import { useNavigate } from 'react-router-dom';

const Landing = () => {
  const clerk = useClerk();
  const { isSignedIn } = useUser();
  const navigate = useNavigate();

  return ( 
    <>
      <div className="landing-page bg-background">
        {/* Hero section */}
        <HeroSection
          isSignedIn={!!isSignedIn}
          openDashboard={() => navigate('/dashboard')}
          openSignIn={() => clerk.openSignIn()}
          openSignUp={() => clerk.openSignUp()}
        />
        {/* Futures section */}
        <FeaturesSection features={features} />
        {/* Pricing section */}
        <PricingSection pricingPlans={pricingPlans} />
        {/* CTA section */}
        <CtaSection
          isSignedIn={!!isSignedIn}
          openDashboard={() => navigate('/dashboard')}
          openSignUp={() => clerk.openSignUp()}
        />
        {/* Footer section */}
        <FooterSection />
      </div>
    </>
  );
};

export default Landing;
