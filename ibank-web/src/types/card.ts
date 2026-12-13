export type CardBrand = 'VISA' | 'MASTERCARD';
export type CardType = 'DEBIT' | 'CREDIT';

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