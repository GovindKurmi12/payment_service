export interface AddAmountRequest {
  accountNumber: string;
  amount: number;
}

export interface AccountResponse {
  accountNumber: string;
  balance: number;
  currency: string;
  status: string;
  createdAt: Date;
  updatedAt: Date;
}

export interface BalanceResponse {
  accountNumber: string;
  balance: number;
  currency: string;
  lastUpdated: Date;
}

export interface TransferRequest {
  fromAccountNumber: string;
  toAccountNumber: string;
  amount: number;
  description?: string;
}

export interface TransferResponse {
  transactionId: string;
  fromAccountNumber: string;
  toAccountNumber: string;
  amount: number;
  status: string;
  timestamp: Date;
}

