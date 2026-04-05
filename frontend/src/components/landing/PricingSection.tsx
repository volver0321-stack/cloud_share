import type { PricingPlan } from '@/assets/data';
import { cn } from '@/lib/utils';
import {
  Card,
  CardAction,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from '../ui/card';
import { Button } from '../ui/button';
import { Check } from 'lucide-react';

type PricingSectionProps = {
  pricingPlans: PricingPlan[];
};

const PricingSection = ({ pricingPlans }: PricingSectionProps) => {
  return (
    <>
      <div className="py-20 bg-muted">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="text-center">
            <h2 className="text-3xl font-extrabold text-foreground sm:text-4xl">
              シンプルな料金体系
            </h2>
            <p className="mt-5 max-w-2xl mx-auto text-xl text-muted-foreground">
              あなたに合ったプランをお選びください
            </p>
          </div>

          <div className="mt-16 grid gap-5 space-y-10 lg:space-y-0 lg:grid-cols-3 lg:gap-10">
            {pricingPlans.map((_PricingPlan, index) => (
              <Card
                key={index}
                className={cn(
                  'h-full',
                  _PricingPlan.highlighted && 'ring-2 ring-brand-icon/60',
                )}
              >
                <CardHeader>
                  <CardTitle className="text-2xl font-extrabold">
                    {_PricingPlan.name}
                  </CardTitle>
                  <CardDescription> {_PricingPlan.description}</CardDescription>
                  <CardDescription className="mt-3 text-2xl font-bold text-foreground">
                    {_PricingPlan.price}
                  </CardDescription>
                  <CardAction>
                    {_PricingPlan.highlighted ? (
                      <span className="inline-flex items-center rounded-md bg-secondary px-3 py-1 text-xs font-semibold text-secondary-foreground">
                        popular
                      </span>
                    ) : null}
                  </CardAction>
                </CardHeader>
                <CardContent className="flex flex-1 flex-col bg-muted/50 pt-5 pb-5">
                  <ul className="space-y-1">
                    {_PricingPlan.features.map((feature) => (
                      <li
                        key={feature}
                        className="flex items-center gap-2 text-muted-foreground"
                      >
                        <Check className="size-4 text-success-icon" />
                        <span className="text-muted-foreground">{feature}</span>
                      </li>
                    ))}
                  </ul>
                </CardContent>
                <CardFooter className="mt-auto w-full">
                  <Button
                    className={cn(
                      'w-full',
                      _PricingPlan.highlighted &&
                        'bg-brand text-brand-foreground hover:bg-brand-hover',
                    )}
                  >
                    {_PricingPlan.cta}
                  </Button>
                </CardFooter>
              </Card>
            ))}
          </div>
        </div>
      </div>
    </>
  );
};

export default PricingSection;
