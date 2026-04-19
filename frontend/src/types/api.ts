export type FileMetaData = {
  id: string;
  name: string;
  size: number;
  type: string;
  isPublic: boolean;
  uploadedAt: string;
};

export type PaymentHistory = {
  orderId: string;
  planId: string;
  amount: number;
  currency: string;
  creditsAdded: number;
  status: string;
  transactionDate: string;
};
