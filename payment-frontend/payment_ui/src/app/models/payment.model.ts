export interface PaymentRequest {
  userId: string;
  accountNumber: string;
  recipientAccount: string;
  amount: number;
  description: string;
}

export interface PaymentResponse {
  transactionId: string;
  userId: string;
  accountNumber: string;
  recipientAccount: string;
  amount: number;
  status: string;
  description: string;
  createdAt: Date;
  updatedAt: Date;
}

export interface PaymentSummary {
  totalPayments: number;
  totalAmount: number;
  successfulPayments: number;
  failedPayments: number;
  pendingPayments: number;
}

export interface PartialRefundRequest {
  transactionId: string;
  refundAmount: number;
}

export interface PaymentSearchRequest {
  userId?: string;
  fromDate?: Date;
  toDate?: Date;
  status?: string;
  minAmount?: number;
  maxAmount?: number;
  page?: number;
  pageSize?: number;
}

export interface PaymentSearchResponse {
  totalCount: number;
  page: number;
  pageSize: number;
  payments: PaymentResponse[];
}

export interface BulkPaymentRequest {
  payments: PaymentRequest[];
}

export interface PaymentAnalytics {
  totalTransactions: number;
  totalAmount: number;
  successRate: number;
  averageTransactionAmount: number;
  transactionsByStatus: {
    [key: string]: number;
  };
}

export interface PaymentAudit {
  id: string;
  transactionId: string;
  action: string;
  details: string;
  timestamp: Date;
  user: string;
}

