import type { PricingPlan } from '@/assets/data';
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

type PricingSectionProps = {
  pricingPlans: PricingPlan[];
};

const PricingSection = ({ pricingPlans }: PricingSectionProps) => {
  return (
    <>
      <div className="py-20 bg-gray-50">
        <div className="max-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center">
            <h2 className="text-3xl font-extrabold text-gray-800 sm:text-4xl">
              シンプルな料金体系
            </h2>
            <p className="mt-5 max-w-2xl mx-auto text-xl text-gray-500">
              あなたに合ったプランをお選びください
            </p>
          </div>

          <div className="mt-16 grid space-y-10 lg:space-y-0 lg:grid-cols-3 lg:gap-8">
            {pricingPlans.map((_PricingPlan, index) => (
              <Card
                key={index}
                className={
                  _PricingPlan.highlighted
                    ? 'ring-2 ring-purple-500/60'
                    : undefined
                }
              >
                <CardHeader>
                  <CardTitle className="text-2xl font-extrabold">
                    {_PricingPlan.name}
                  </CardTitle>
                  <CardDescription> {_PricingPlan.description}</CardDescription>
                  <CardDescription className="mt-3 text-2xl font-bold text-gray-800">
                    {_PricingPlan.price}
                  </CardDescription>
                  <CardAction>
                    {_PricingPlan.highlighted ? (
                      <span className="inline-flex items-center rounded-md bg-gray-600 px-3 py-1 text-xs font-semibold text-white">
                        popular
                      </span>
                    ) : null}
                  </CardAction>
                </CardHeader>
                <CardContent className="bg-gray-100 pt-5 pb-5">
                  <ul className="space-y-1">
                    {_PricingPlan.features.map((feature) => (
                      <li key={feature} className="text-gray-500">
                        {feature}
                      </li>
                    ))}
                  </ul>
                </CardContent>
                <CardFooter>
                  <Button
                    className={
                      _PricingPlan.highlighted
                        ? 'w-full bg-purple-600 text-white hover:bg-purple-700'
                        : 'w-full'
                    }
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
