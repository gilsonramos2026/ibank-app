import type { TransactionType } from '../types/transaction';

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