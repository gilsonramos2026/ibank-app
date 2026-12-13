import type { TransactionCategory } from '../types/transaction';

export const categoryColor: Record<TransactionCategory, string> = {
  TRANSFER: 'bg-brand-500',
  SHOPPING: 'bg-pink-500',
  FOOD: 'bg-orange-500',
  BILLS: 'bg-sky-500',
  TRANSPORT: 'bg-teal-500',
  ENTERTAINMENT: 'bg-fuchsia-500',
  HEALTH: 'bg-emerald-500',
  SALARY: 'bg-lime-500',
  SAVINGS: 'bg-indigo-400',
  EXCHANGE: 'bg-cyan-500',
  TOPUP: 'bg-amber-500',
  CASH: 'bg-slate-500',
  OTHER: 'bg-slate-400',
};