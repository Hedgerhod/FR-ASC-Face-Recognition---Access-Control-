export interface PaymentStatusUpdate {
  paymentId: string;
  transactionId: string | null;
  status: string;
  previousStatus: string | null;
  amount: number;
  currency: string;
  description: string;
  packageName: string;
  updatedAt: string;
  customerId: string;
  customerName: string;
  customerEmail: string;
}
