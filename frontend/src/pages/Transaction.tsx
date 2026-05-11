import DashboardLayout from '@/layout/DashboardLayout';
import { Badge } from '@/components/ui/badge';
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import apiEndpoints from '@/util/apiEndpoint';
import { useAuth } from '@clerk/react';
import axios from 'axios';
import { Loader2 } from 'lucide-react';
import { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import type { PaymentHistory } from '@/types/api';
import { formatAmount, formatDate, statusVariant } from '@/util/formatters';
import { extractArrayData } from '@/util/extractArrayData';

const Transaction = () => {
  const [payments, setPayments] = useState<PaymentHistory[]>([]);
  const [loading, setLoading] = useState(true);
  const { getToken, isLoaded, isSignedIn } = useAuth();

  useEffect(() => {
    const fetchPaymentHistory = async () => {
      if (!isLoaded || !isSignedIn) return;

      setLoading(true);

      try {
        const token = await getToken();
        if (!token) return;

        const response = await axios.get<PaymentHistory[]>(
          apiEndpoints.PAYMENT_HISTORY,
          {
            headers: { Authorization: `Bearer ${token}` },
          },
        );

        const nextPayments = extractArrayData<PaymentHistory>(response.data, [
          'payments',
          'data',
        ]);

        if (!Array.isArray(response.data)) {
          console.error(
            'Unexpected payments response shape:',
            response.data,
          );
        }

        setPayments(nextPayments);
      } catch (error) {
        console.error('Failed to fetch payment history:', error);
        toast.error('取引履歴の取得に失敗しました。');
      } finally {
        setLoading(false);
      }
    };

    fetchPaymentHistory();
  }, [getToken, isLoaded, isSignedIn]);

  return (
    <DashboardLayout
      title="取引履歴"
      description="支払い履歴や利用に関する記録を確認できます。"
    >
      <Card className="min-h-[260px]">
        <CardHeader>
          <CardTitle>取引履歴</CardTitle>
          <CardDescription>
            クレジット購入の履歴を確認できます。
          </CardDescription>
        </CardHeader>
        <CardContent>
          {loading ? (
            <div className="flex min-h-[160px] items-center justify-center text-sm text-muted-foreground">
              <Loader2 className="mr-2 size-4 animate-spin" />
              読み込み中
            </div>
          ) : payments.length === 0 ? (
            <div className="flex min-h-[160px] items-center justify-center text-sm text-muted-foreground">
              まだ取引履歴はありません。
            </div>
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>日時</TableHead>
                  <TableHead>注文ID</TableHead>
                  <TableHead>プラン</TableHead>
                  <TableHead className="text-right">金額</TableHead>
                  <TableHead className="text-right">Credits</TableHead>
                  <TableHead>ステータス</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {payments.map((payment) => (
                  <TableRow key={payment.orderId}>
                    <TableCell>{formatDate(payment.transactionDate)}</TableCell>
                    <TableCell className="max-w-[220px] truncate font-mono text-xs">
                      {payment.orderId}
                    </TableCell>
                    <TableCell className="capitalize">{payment.planId}</TableCell>
                    <TableCell className="text-right">
                      {formatAmount(payment.amount, payment.currency)}
                    </TableCell>
                    <TableCell className="text-right">
                      {payment.creditsAdded}
                    </TableCell>
                    <TableCell>
                      <Badge variant={statusVariant(payment.status)}>
                        {payment.status}
                      </Badge>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>
    </DashboardLayout>
  );
};

export default Transaction;
