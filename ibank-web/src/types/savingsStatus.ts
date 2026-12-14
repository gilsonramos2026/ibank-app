export type SavingsStatus = "ACTIVE" | "CLOSED";

export interface InterestRate {
  id: number;
  termMonths: number;
  annualRate: number;
  minAmount: number;
}

export interface Savings {
  id: number;
  name: string;
  principal: number;
  currency: string;
  termMonths: number;
  annualRate: number;
  openedAt: string;
  maturityDate: string;
  status: SavingsStatus;
  accruedInterest: number;
  projectedInterest: number;
  sourceAccountId: number;
  closedAt?: string;
}

export interface CloseSavingsResult {
  savings: Savings;
  interest: number;
  payout: number;
  early: boolean;
}
