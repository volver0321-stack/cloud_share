import {
  CreditCard,
  Files,
  LayoutDashboard,
  Receipt,
  Upload,
} from 'lucide-react';

export const features = [
  {
    iconName: 'ArrowUpCircle',
    iconColor: 'text-brand-icon',
    title: '簡単ファイルアップロード',
    description:
      '直感的なドラッグ＆ドロップ操作で、すばやくファイルをアップロードできます。',
  },
  {
    iconName: 'Shield',
    iconColor: 'text-success-icon',
    title: '安全なストレージ',
    description: 'ファイルは暗号化され、クラウド基盤上で安全に保存されます。',
  },
  {
    iconName: 'Share2',
    iconColor: 'text-brand-icon',
    title: 'シンプル共有',
    description:
      '管理可能な安全なリンクで、誰とでも簡単にファイルを共有できます。',
  },
  {
    iconName: 'CreditCard',
    iconColor: 'text-warning-icon',
    title: '柔軟なクレジット',
    description: '使った分だけ支払える、クレジットベースの料金体系です。',
  },
  {
    iconName: 'FileText',
    iconColor: 'text-destructive',
    title: 'ファイル管理',
    description:
      'どのデバイスからでも、ファイルの整理・プレビュー・管理が可能です。',
  },
  {
    iconName: 'Clock',
    iconColor: 'text-brand-icon-secondary',
    title: '取引履歴',
    description: 'クレジットの購入や利用状況をすべて確認できます。',
  },
];

export type FeatureItem = (typeof features)[number];

export const pricingPlans = [
  {
    name: 'Free',
    price: '¥0',
    description: 'まずは気軽に始めたい方向け',
    features: [
      'ファイルアップロード 5件',
      '基本的なファイル共有',
      '7日間のファイル保持',
      'メールサポート',
    ],
    cta: 'Get Started',
    highlighted: false,
  },
  {
    name: 'Premium',
    price: '¥500',
    description: 'より多く利用する個人向け',
    features: [
      'ファイルアップロード 500件',
      '高度なファイル共有',
      '30日間のファイル保持',
      '優先メールサポート',
      'ファイル分析',
    ],
    cta: 'Go Premium',
    highlighted: true,
  },
  {
    name: 'Ultimate',
    price: '¥2500',
    description: 'チーム・法人利用向け',
    features: [
      'ファイルアップロード 5000件',
      'チーム共有機能',
      '無制限のファイル保持',
      '24時間365日の優先サポート',
      '高度な分析',
      'APIアクセス',
    ],
    cta: 'Go Ultimate',
    highlighted: false,
  },
];

export type PricingPlan = (typeof pricingPlans)[number];

//side menu bar options
export const sideMenuBarOptions = [
  {
    id: '01',
    label: 'Dashboard',
    icon: LayoutDashboard,
    path: '/dashboard',
  },
  {
    id: '02',
    label: 'Upload',
    icon: Upload,
    path: '/upload',
  },
  {
    id: '03',
    label: 'My Files',
    icon: Files,
    path: '/my-files',
  },
  {
    id: '04',
    label: 'Subscription',
    icon: CreditCard,
    path: '/subscriptions',
  },
  {
    id: '05',
    label: 'Transactions',
    icon: Receipt,
    path: '/transactions',
  },
];


export type sideMenuBarOption = (typeof sideMenuBarOptions)[number];
