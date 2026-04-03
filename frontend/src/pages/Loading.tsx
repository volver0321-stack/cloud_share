import { features, pricingPlans } from '@/assets/data';
import CtaSection from '@/components/landing/CtaSection';
import FeaturesSection from '@/components/landing/FeaturesSection';
import FooterSection from '@/components/landing/FooterSection';
import HeroSection from '@/components/landing/HeroSection';
import PricingSection from '@/components/landing/PricingSection';
import TestimonialsSection from '@/components/landing/TestimonialsSection';

const Loading = () => {
  return (
    <>
      <div className="landing-page bg-background">
        {/* Hero section */}
        <HeroSection />
        {/* Futures section */}
        <FeaturesSection features={features} />
        {/* Pricing section */}
        <PricingSection pricingPlans={pricingPlans} />
        {/* Testimonials section */}
        <TestimonialsSection />
        {/* CTA section */}
        <CtaSection />
        {/* Footer section */}
        <FooterSection />
      </div>
    </>
  );
};

export default Loading;
