import { createServiceAxios } from "@/utils/axiosInstance";

export interface Transaction {
  id: string;
  type: string;
  status: string;
  amount: number;
  currency: string;
  description: string;
  createdAt: string;
  updatedAt: string;
  customerPackageId: number;
  packageName: string;
  paymentGatewayId: string;
  transactionId: string;
  approvalUrl: string | null;
}

export interface TransactionResponse {
  statusCode: number;
  timestamp: string;
  message: string;
  success: boolean;
  data: {
    content: Transaction[];
    pageNo: number;
    pageSize: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
  };
}

export const getTransactionHistory = async (
  page: number = 0,
  size: number = 10,
  search?: string,
  status?: string,
  paymentMethod?: string,
  packageName?: string,
  startDate?: string,
  endDate?: string,
  minAmount?: number,
  maxAmount?: number,
  sortBy?: string,
  sortDir?: string
): Promise<TransactionResponse> => {
  const axiosInstance = createServiceAxios("payment");

  const params = new URLSearchParams();
  params.append("page", page.toString());
  params.append("size", size.toString());

  if (search) params.append("search", search);
  if (status) params.append("status", status);
  if (paymentMethod) params.append("paymentMethod", paymentMethod);
  if (packageName) params.append("packageName", packageName);
  if (startDate) params.append("startDate", startDate);
  if (endDate) params.append("endDate", endDate);
  if (minAmount) params.append("minAmount", minAmount.toString());
  if (maxAmount) params.append("maxAmount", maxAmount.toString());
  if (sortBy) params.append("sortBy", sortBy);
  if (sortDir) params.append("sortDir", sortDir);

  const response = await axiosInstance.get(
    `/transactions?${params.toString()}`
  );
  return response.data;
};

// Mock data for testing if API is not available
export const getMockTransactionHistory = async (
  page: number = 0,
  size: number = 10
): Promise<TransactionResponse> => {
  const mockTransactions: Transaction[] = [
    {
      id: "94de9d75-11ae-49e9-a2b0-19d80f200b96",
      type: "payment",
      status: "COMPLETED",
      amount: 80000.0,
      currency: "VND",
      description: "Payment for register package service Normal",
      createdAt: "2025-07-23T15:53:56.550730Z",
      updatedAt: "2025-07-23T15:54:35.824567Z",
      customerPackageId: 115,
      packageName: "Normal",
      paymentGatewayId: "PAYID-NCAQLFQ4JF49659RR379252M",
      transactionId: "1NN414813L410944J",
      approvalUrl: null,
    },
    {
      id: "b7565417-9788-4456-9599-c3989f70b551",
      type: "payment",
      status: "PENDING",
      amount: 130000.0,
      currency: "VND",
      description: "Payment for register package service Premium",
      createdAt: "2025-07-22T07:53:30.620774Z",
      updatedAt: "2025-07-22T07:53:56.655778Z",
      customerPackageId: 109,
      packageName: "Premium",
      paymentGatewayId: "PAYID-NB7UG6Y93004195KD388681L",
      transactionId: "4FH86855A0095991J",
      approvalUrl:
        "https://www.sandbox.paypal.com/cgi-bin/webscr?cmd=_express-checkout&token=EC-123456789",
    },
    {
      id: "c1234567-1234-1234-1234-123456789abc",
      type: "payment",
      status: "FAILED",
      amount: 50000.0,
      currency: "VND",
      description: "Payment for register package service Basic",
      createdAt: "2025-07-21T10:30:00.000000Z",
      updatedAt: "2025-07-21T10:35:00.000000Z",
      customerPackageId: 110,
      packageName: "Basic",
      paymentGatewayId: "PAYID-FAILED123456",
      transactionId: "FAILED123456",
      approvalUrl: null,
    },
  ];

  return {
    statusCode: 200,
    timestamp: new Date().toISOString(),
    message: "Transactions retrieved successfully",
    success: true,
    data: {
      content: mockTransactions,
      pageNo: page,
      pageSize: size,
      totalElements: 29,
      totalPages: 3,
      last: false,
    },
  };
};
