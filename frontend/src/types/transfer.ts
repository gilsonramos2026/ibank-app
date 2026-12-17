export type TransferStatus = 'PENDING' | 'COMPLETED' | 'CANCELLED' | 'EXPIRED';

export interface TransferRequest {
  fromAccountId: number;
  toAccountNumber: string;
  bankName?: string;
  recipientName?: string;
  amount: number;
  note?: string;
  saveBeneficiary: boolean;
}

export interface Transfer {
  id: number;
  reference: string;
  status: TransferStatus;
  fromAccountId: number;
  fromAccountNumber: string;
  toAccountNumber: string;
  recipientName: string;
  bankName: string;
  amount: number;
  fee: number;
  total: number;
  currency: string;
  note?: string;
  externalBank: boolean;
  createdAt: string;
  expiresAt: string;
  transactionReference?: string;
  devOtp?: string;
}

export interface Beneficiary {
  id: number;
  name: string;
  accountNumber: string;
  bankName?: string;
  phone?: string;
  favorite: boolean;
  createdAt: string;
}

export interface BeneficiaryInput {
  name: string;
  accountNumber: string;
  bankName?: string;
  phone?: string;
  favorite: boolean;
}