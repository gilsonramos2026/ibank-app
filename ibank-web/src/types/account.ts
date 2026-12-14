export type AccountType = 'CHECKING' | 'SAVINGS';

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