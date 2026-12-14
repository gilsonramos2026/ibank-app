import type { TransactionCategory } from '../types/transaction';

export const categoryLabel: Record<TransactionCategory, string> = {
  TRANSFER: 'Transferências',
  SHOPPING: 'Compras',
  FOOD: 'Alimentação',
  BILLS: 'Contas',
  TRANSPORT: 'Transporte',
  ENTERTAINMENT: 'Lazer',
  HEALTH: 'Saúde',
  SALARY: 'Salário',
  SAVINGS: 'Poupança',
  EXCHANGE: 'Câmbio',
  TOPUP: 'Recargas',
  CASH: 'Saques',
  OTHER: 'Outros',
};