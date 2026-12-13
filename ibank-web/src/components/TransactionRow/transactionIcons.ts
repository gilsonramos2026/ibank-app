import {
  ArrowDownLeft,
  ArrowLeftRight,
  ArrowUpRight,
  Banknote,
  CreditCard,
  PiggyBank,
  Receipt,
  ShoppingBag,
  Smartphone,
  type LucideIcon,
} from 'lucide-react';
import type { TransactionType } from '../../types/transaction';

export const transactionIcons: Record<TransactionType, LucideIcon> = {
  TRANSFER_OUT: ArrowUpRight,
  TRANSFER_IN: ArrowDownLeft,
  DEPOSIT: ArrowDownLeft,
  WITHDRAWAL: Banknote,
  EXCHANGE_OUT: ArrowLeftRight,
  EXCHANGE_IN: ArrowLeftRight,
  MOBILE_TOPUP: Smartphone,
  BILL_PAYMENT: Receipt,
  CARD_REPAYMENT: CreditCard,
  CARD_PURCHASE: ShoppingBag,
  SAVINGS_DEPOSIT: PiggyBank,
  SAVINGS_WITHDRAWAL: PiggyBank,
};