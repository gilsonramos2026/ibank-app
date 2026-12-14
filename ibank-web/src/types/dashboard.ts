import type { Account } from "./account";
import type { Card } from "./card";
import type { Transaction, TransactionCategory } from "./transaction";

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