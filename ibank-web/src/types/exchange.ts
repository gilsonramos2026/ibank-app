export interface Rate {
  currencyCode: string;
  currencyName: string;
  flag: string;
  usdRate: number;
  buy: number;
  sell: number;
}

export interface Quote {
  from: string;
  to: string;
  amount: number;
  rate: number;
  fee: number;
  converted: number;
}

export interface ExchangeResult {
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