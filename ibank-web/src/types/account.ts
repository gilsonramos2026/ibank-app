import type { Direction } from './common';

export type AccountType = 'CHECKING' | 'SAVINGS';
export type CardBrand = 'VISA' | 'MASTERCARD';
export type CardType = 'DEBIT' | 'CREDIT';

export type TransactionType =
  | 'TRANSFER_OUT'
  | 'TRANSFER_IN'
  | 'DEPOSIT'
  | 'WITHDRAWAL'
  | 'EXCHANGE_OUT'
  | 'EXCHANGE_IN'
  | 'MOBILE_TOPUP'
  | 'BILL_PAYMENT'
  | 'CARD_REPAYMENT'
  | 'CARD_PURCHASE'
  | 'SAVINGS_DEPOSIT'
  | 'SAVINGS_WITHDRAWAL';

export type TransactionCategory =
  | 'TRANSFER'
  | 'SHOPPING'
  | 'FOOD'
  | 'BILLS'
  | 'TRANSPORT'
  | 'ENTERTAINMENT'
  | 'HEALTH'
  | 'SALARY'
  | 'DEPOSIT'
  | 'SAVINGS'
  | 'EXCHANGE'
  | 'TOPUP'
  | 'CASH'
  | 'OTHER';

export interface Account {
  id: number;
  accountNumber: string;
  type: AccountType;
  currency: string;
  balance: number;
  active: boolean;
  createdAt: string;
}

export interface AccountLookup {
  accountNumber: string;
  ownerName: string;
  currency: string;
  bankName: string;
}

export interface Card {
  id: number;
  accountId: number;
  maskedNumber: string;
  holderName: string;
  expiry: string;
  brand: CardBrand;
  type: CardType;
  locked: boolean;
  currency: string;
  creditLimit: number;
  outstandingBalance: number;
  availableCredit?: number;
}

export interface Transaction {
  id: number;
  reference: string;
  accountId: number;
  accountNumber: string;
  type: TransactionType;
  direction: Direction;
  category: TransactionCategory;
  amount: number;
  fee: number;
  currency: string;
  balanceAfter?: number;
  description?: string;
  counterpartName?: string;
  counterpartAccount?: string;
  status: string;
  createdAt: string;
}

export interface TransactionFilter {
  accountId?: number;
  type?: TransactionType | '';
  direction?: Direction | '';
  category?: TransactionCategory | '';
  from?: string;
  to?: string;
  q?: string;
  page?: number;
  size?: number;
}