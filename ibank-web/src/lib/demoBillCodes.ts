import type { BillType } from "../types";

/** Codigos de demonstracao carregados pelo seed do backend. */
export const demoBillCodes: Record<BillType, string> = {
  ELECTRIC: 'PE04000123',
  WATER: 'WT88001',
  INTERNET: 'NET550021',
  GAS: 'GS77120',
  TV: 'TV33009',
};