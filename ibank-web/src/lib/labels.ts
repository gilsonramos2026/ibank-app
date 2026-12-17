import type { BillType, TransactionCategory, TransactionType } from "../types";

export const txTypeLabel: Record<TransactionType, string> = {
  TRANSFER_OUT: 'Transferência enviada',
  TRANSFER_IN: 'Transferência recebida',
  DEPOSIT: 'Depósito',
  WITHDRAWAL: 'Saque',
  EXCHANGE_OUT: 'Câmbio (saída)',
  EXCHANGE_IN: 'Câmbio (entrada)',
  MOBILE_TOPUP: 'Recarga de celular',
  BILL_PAYMENT: 'Pagamento de conta',
  CARD_REPAYMENT: 'Pagamento de fatura',
  CARD_PURCHASE: 'Compra no cartão',
  SAVINGS_DEPOSIT: 'Aplicação',
  SAVINGS_WITHDRAWAL: 'Resgate',
};

export const categoryLabel: Record<TransactionCategory, string> = {
  TRANSFER: 'Transferências',
  SHOPPING: 'Compras',
  FOOD: 'Alimentação',
  BILLS: 'Contas',
  TRANSPORT: 'Transporte',
  ENTERTAINMENT: 'Lazer',
  HEALTH: 'Saúde',
  SALARY: 'Salário',
  DEPOSIT: 'Depósitos',
  SAVINGS: 'Poupança',
  EXCHANGE: 'Câmbio',
  TOPUP: 'Recargas',
  CASH: 'Saques',
  OTHER: 'Outros',
};

export const categoryColor: Record<TransactionCategory, string> = {
  TRANSFER: 'bg-brand-500',
  SHOPPING: 'bg-pink-500',
  FOOD: 'bg-orange-500',
  BILLS: 'bg-sky-500',
  TRANSPORT: 'bg-teal-500',
  ENTERTAINMENT: 'bg-fuchsia-500',
  HEALTH: 'bg-emerald-500',
  SALARY: 'bg-lime-500',
  DEPOSIT: 'bg-green-500',
  SAVINGS: 'bg-indigo-400',
  EXCHANGE: 'bg-cyan-500',
  TOPUP: 'bg-amber-500',
  CASH: 'bg-slate-500',
  OTHER: 'bg-slate-400',
};

export const billLabel: Record<BillType, string> = {
  ELECTRIC: 'Energia',
  WATER: 'Água',
  INTERNET: 'Internet',
  GAS: 'Gás',
  TV: 'TV a cabo',
};

/** Codigos de demonstracao carregados pelo seed do backend. */
export const demoBillCodes: Record<BillType, string> = {
  ELECTRIC: 'PE04000123',
  WATER: 'WT88001',
  INTERNET: 'NET550021',
  GAS: 'GS77120',
  TV: 'TV33009',
};

export const termLabel = (months: number) => (months === 1 ? '1 mês' : months % 12 === 0 ? `${months / 12} ${months === 12 ? 'ano' : 'anos'}` : `${months} meses`);
