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
    iconColor: 'text-purple-500',
    title: '簡単ファイルアップロード',
    description:
      '直感的なドラッグ＆ドロップ操作で、すばやくファイルをアップロードできます。',
  },
  {
    iconName: 'Shield',
    iconColor: 'text-green-500',
    title: '安全なストレージ',
    description: 'ファイルは暗号化され、クラウド基盤上で安全に保存されます。',
  },
  {
    iconName: 'Share2',
    iconColor: 'text-purple-500',
    title: 'シンプル共有',
    description:
      '管理可能な安全なリンクで、誰とでも簡単にファイルを共有できます。',
  },
  {
    iconName: 'CreditCard',
    iconColor: 'text-orange-500',
    title: '柔軟なクレジット',
    description: '使った分だけ支払える、クレジットベースの料金体系です。',
  },
  {
    iconName: 'FileText',
    iconColor: 'text-red-500',
    title: 'ファイル管理',
    description:
      'どのデバイスからでも、ファイルの整理・プレビュー・管理が可能です。',
  },
  {
    iconName: 'Clock',
    iconColor: 'text-indigo-500',
    title: '取引履歴',
    description: 'クレジットの購入や利用状況をすべて確認できます。',
  },
];

export type FeatureItem = (typeof features)[number];

export const pricingPlans = [
  {
    name: 'Free',
    price: '0円',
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
    price: '500円',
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
    price: '2500円',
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

export const testimonials = [
  {
    name: 'Sarah Johnson',
    role: 'Marketing Director',
    company: 'CreativeMinds Inc.',
    image: 'https://randomuser.me/api/portraits/women/32.jpg',
    quote:
      'CloudShare has transformed how our team collaborates on creative assets. The secure sharing and intuitive interface have made file management a breeze.',
    rating: 5,
  },
  {
    name: 'Michael Chen',
    role: 'Freelance Designer',
    company: 'Self-employed',
    image: 'https://randomuser.me/api/portraits/men/46.jpg',
    quote:
      "As a freelancer, I need to share large design files with clients securely. CloudShare's simple interface and reasonable pricing make it my go-to solution.",
    rating: 5,
  },
  {
    name: 'Priya Sharma',
    role: 'Project Manager',
    company: 'TechSolutions Ltd.',
    image: 'https://randomuser.me/api/portraits/women/65.jpg',
    quote:
      'Managing project files across multiple teams used to be a nightmare until we found CloudShare. Now everything is organized and accessible exactly when we need it.',
    rating: 4,
  },
];
//side menu bar options
export const SIDE_MENU_DATA = [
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
