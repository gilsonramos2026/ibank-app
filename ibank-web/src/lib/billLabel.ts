import type { BillType } from "../types";

export const billLabel: Record<BillType, string> = {
  ELECTRIC: 'Energia',
  WATER: 'Água',
  INTERNET: 'Internet',
  GAS: 'Gás',
  TV: 'TV a cabo',
};