import DashboardLayout from '@/layout/DashboardLayout';
import {
  Card,
  CardAction,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Check, CreditCard, Loader2 } from 'lucide-react';
import { useEffect, useState } from 'react';
import apiEndpoints from '@/util/apiEndpoint';
import { useAuth } from '@clerk/react';
import axios from 'axios';
import toast from 'react-hot-toast';
import { pricingPlans } from '@/assets/data';
import { cn } from '@/lib/utils';
import { useUserCredit } from '@/hooks/useUserCredit';
import { useSearchParams } from 'react-router-dom';

type CheckoutPlanId = 'premium' | 'ultimate';

const Subscribe = () => {
  const [loadingPlanId, setLoadingPlanId] = useState<string | null>(null);
  const { getToken, isLoaded, isSignedIn } = useAuth();
  const { credits, fetchUserCredits } = useUserCredit();
  const [searchParams, setSearchParams] = useSearchParams();

  useEffect(() => {
    if (isLoaded && isSignedIn) {
      fetchUserCredits();
    }
  }, [fetchUserCredits, isLoaded, isSignedIn]);

  useEffect(() => {
    const sessionId = searchParams.get('session_id');

    if (!sessionId) {
      return;
    }

    toast.success('決済が完了しました。クレジットを更新しました。');
    fetchUserCredits();
    setSearchParams({}, { replace: true });
  }, [fetchUserCredits, searchParams, setSearchParams]);

  const creditPackPlans = pricingPlans.filter(
    (
      plan,
    ): plan is (typeof pricingPlans)[number] & { planId: CheckoutPlanId } =>
      plan.planId === 'premium' || plan.planId === 'ultimate',
  );

  const handleCheckout = async (planId: CheckoutPlanId) => {
    setLoadingPlanId(planId);

    try {
      const token = await getToken();
      if (!token) {
        throw new Error('Authentication token is not ready');
      }

      const response = await axios.post(
        apiEndpoints.CREATE_CHECKOUT_SESSION,
        { planId },
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        },
      );

      const checkoutUrl = response.data.url;

      if (!checkoutUrl) {
        throw new Error('Checkout URL is missing');
      }

      window.location.href = checkoutUrl;
    } catch (error) {
      console.error('Failed to create checkout session:', error);
      toast.error('決済ページを開けませんでした。');
    } finally {
      setLoadingPlanId(null);
    }
  };

  return (
    <DashboardLayout
      title="サブスクリプション"
      description="現在のプランと利用可能なクレジットを確認できます。"
    >
      <Card className="w-full">
        <CardHeader>
          <CardTitle>サブスクリプション</CardTitle>
          <CardDescription>
            現在のプランと利用可能なクレジットを確認できます。
          </CardDescription>
        </CardHeader>
        <CardContent className="w-full flex flex-col gap-10">
          <div className="bg-muted p-5 rounded">
            <div className="flex flex-col  gap-3 ">
              <div className="flex items-center gap-3 ">
                <CreditCard className="size-5 text-brand " />
                <h2 className="text-lg text-foreground">
                  クレジット残高:<span className="text-brand"> {credits}</span>
                </h2>
              </div>
              <div>
                <span>
                  あなたは現在、{credits}つのファイルをアップロード可能です。
                </span>
              </div>
            </div>
          </div>
          <div className="grid w-full gap-5 lg:grid-cols-2 lg:gap-10">
            {creditPackPlans.map((plan) => (
              <Card
                key={plan.planId}
                className={cn(
                  'h-full w-full',
                  plan.highlighted && 'ring-2 ring-brand-icon/60',
                )}
              >
                <CardHeader>
                  <CardTitle className="text-2xl font-extrabold">
                    {plan.name}
                  </CardTitle>
                  <CardDescription>{plan.description}</CardDescription>
                  <CardDescription className="mt-3 text-2xl font-bold text-foreground">
                    {plan.price}
                  </CardDescription>
                  <CardAction>
                    {plan.highlighted ? (
                      <span className="inline-flex items-center rounded-md bg-secondary px-3 py-1 text-xs font-semibold text-secondary-foreground">
                        popular
                      </span>
                    ) : null}
                  </CardAction>
                </CardHeader>
                <CardContent className="flex flex-1 flex-col bg-muted/50 pt-5 pb-5">
                  <ul className="space-y-1">
                    {plan.features.map((feature) => (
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
                      plan.highlighted &&
                        'bg-brand text-brand-foreground hover:bg-brand-hover',
                    )}
                    onClick={() => handleCheckout(plan.planId)}
                    disabled={loadingPlanId !== null}
                  >
                    {loadingPlanId === plan.planId ? (
                      <>
                        <Loader2 className="mr-2 size-4 animate-spin" />
                        準備中
                      </>
                    ) : (
                      plan.cta
                    )}
                  </Button>
                </CardFooter>
              </Card>
            ))}
          </div>
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default Subscribe;
