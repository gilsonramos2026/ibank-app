import type { Account, Card, Transaction, TransactionCategory } from './account';

export type BranchType = 'BRANCH' | 'ATM';
export type MessageSender = 'BANK' | 'USER';

export interface Branch {
  id: number;
  name: string;
  type: BranchType;
  address: string;
  city: string;
  latitude: number;
  longitude: number;
  phone?: string;
  openingHours?: string;
}

export interface Message {
  id: number;
  sender: MessageSender;
  title?: string;
  body: string;
  read: boolean;
  createdAt: string;
}

export interface Dashboard {
  userName: string;
  baseCurrency: string;
  totalBalance: number;
  accounts: Account[];
  cards: Card[];
  recentTransactions: Transaction[];
  unreadMessages: number;
  monthIncome: number;
  monthExpense: number;
}

export interface MonthlyPoint {
  month: string;
  income: number;
  expense: number;
}

export interface CategoryShare {
  category: TransactionCategory;
  amount: number;
  percentage: number;
}

export interface Report {
  baseCurrency: string;
  totalIncome: number;
  totalExpense: number;
  months: MonthlyPoint[];
  categories: CategoryShare[];
}