import type { FeatureItem } from '@/assets/data';
import {
  ArrowUpCircle,
  Clock,
  CreditCard,
  FileText,
  Share2,
  ShieldIcon,
} from 'lucide-react';
import {
  Card,
  CardAction,
  CardContent,
  CardHeader,
  CardTitle,
} from '../ui/card';

type FeaturesSectionProps = {
  features: FeatureItem[];
};

const FeaturesSection = ({ features }: FeaturesSectionProps) => {
  const renderIcon = (
    iconName: FeatureItem['iconName'],
    iconColor: FeatureItem['iconColor'],
  ) => {
    const iconProps = { size: 25, className: iconColor };

    switch (iconName) {
      case 'ArrowUpCircle':
        return <ArrowUpCircle {...iconProps} />;
      case 'Shield':
        return <ShieldIcon {...iconProps} />;
      case 'Share2':
        return <Share2 {...iconProps} />;
      case 'CreditCard':
        return <CreditCard {...iconProps} />;
      case 'FileText':
        return <FileText {...iconProps} />;
      case 'Clock':
        return <Clock {...iconProps} />;
      default:
        return <FileText {...iconProps} />;
    }
  };
  return (
    <>
      <div className="py-16 bg-background ">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center">
            <h2 className="text-3xl font-extrabold text-foreground sm:text-4xl">
              Everything you need for the file sharing
            </h2>
            <p className="mt-4 max-w-2xl mx-auto text-xl text-muted-foreground">
              Cloudshare
              はデジタルコンテンツを管理するために必要なツールをすべて提供します
            </p>
          </div>
          <div className="mt-16">
            <div className="grid grid-cols-1 gap-8 sm:grid-cols-2 lg:grid-cols-3">
              {features.map((_feature, index) => (
                <Card key={index} className="shadow-sm hover:shadow-md">
                  <CardHeader>
                    <CardTitle>{_feature.title}</CardTitle>
                    <CardAction>
                      {renderIcon(_feature.iconName, _feature.iconColor)}
                    </CardAction>
                  </CardHeader>
                  <CardContent>
                    <p className="text-muted-foreground">
                      {_feature.description}
                    </p>
                  </CardContent>
                </Card>
              ))}
            </div>
          </div>
        </div>
      </div>
    </>
  );
};

export default FeaturesSection;
