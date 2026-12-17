import { Banknote, CreditCard, Landmark } from 'lucide-react';
import type { DepositMethod } from '../../types';

export const AMOUNTS = [50, 100, 200, 500];
export const MAX = 5000; // espelha app.banking.deposit-limit (a validacao oficial e a do backend)

export const METHODS: { value: DepositMethod; label: string; hint: string; icon: typeof Landmark }[] = [
  { value: 'BANK_TRANSFER', label: 'Transferência bancária', hint: 'Crédito imediato (simulado)', icon: Landmark },
  { value: 'CARD', label: 'Cartão de débito', hint: 'De um cartão de outro banco', icon: CreditCard },
  { value: 'CASH_AT_ATM', label: 'Dinheiro no caixa', hint: 'Depósito em espécie', icon: Banknote },
];

export const methodLabel: Record<DepositMethod, string> = {
  BANK_TRANSFER: 'Transferência bancária',
  CARD: 'Cartão de débito',
  CASH_AT_ATM: 'Dinheiro no caixa',
};