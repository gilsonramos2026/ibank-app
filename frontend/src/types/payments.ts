export type BillType = 'ELECTRIC' | 'WATER' | 'INTERNET' | 'GAS' | 'TV';
export type WithdrawalMethod = 'ATM' | 'BRANCH';
export type WithdrawalStatus = 'READY' | 'CANCELLED' | 'EXPIRED';
export type DepositMethod = 'CARD' | 'BANK_TRANSFER' | 'CASH_AT_ATM';

export interface DepositInput {
  accountId: number;
  amount: number;
  method: DepositMethod;
  note?: string;
}

export interface Deposit {
  id: number;
  reference: string;
  accountId: number;
  accountNumber: string;
  amount: number;
  currency: string;
  method: DepositMethod;
  balanceAfter: number;
  note?: string;
  createdAt: string;
}

export interface BillTypeInfo {
  code: BillType;
  label: string;
}

export interface Invoice {
  id: number;
  type: BillType;
  customerCode: string;
  customerName: string;
  address?: string;
  provider: string;
  period: string;
  amount: number;
  fee: number;
  total: number;
  currency: string;
  dueDate: string;
  paid: boolean;
}

export interface PayBillResult {
  reference: string;
  invoice: Invoice;
  accountId: number;
  paidAt: string;
}

export interface Carrier {
  code: string;
  name: string;
}

export interface TopupResult {
  reference: string;
  phoneNumber: string;
  carrier: string;
  amount: number;
  currency: string;
  createdAt: string;
}

export interface Withdrawal {
  id: number;
  code: string;
  amount: number;
  currency: string;
  method: WithdrawalMethod;
  status: WithdrawalStatus;
  branchName?: string;
  expiresAt: string;
  createdAt: string;
}