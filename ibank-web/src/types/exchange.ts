export interface RateResponse {
  currencyCode: string;
  currencyName: string;
  flag: string | null;
  usdRate: number;
  buy: number;
  sell: number;
}

export interface QuoteRequest {
  from: string;
  to: string;
  amount: number;
}

export interface QuoteResponse {
  from: string;
  to: string;
  amount: number;
  rate: number;
  fee: number;
  converted: number;
}

export interface ExchangeRequest {
  fromAccountId: number;
  toAccountId: number;
  amount: number;
}

export interface ExchangeResponse {
  reference: string;
  fromAccountId: number;
  toAccountId: number;
  fromCurrency: string;
  toCurrency: string;
  sold: number;
  bought: number;
  rate: number;
  fee: number;
  createdAt: string;
}