import type { WithdrawalStatus } from "../../types";

export const AMOUNTS = [50, 100, 200, 500];

export const STATUS: Record<WithdrawalStatus, { label: string; tone: 'green' | 'red' | 'slate' }> = {
  READY: { label: 'Pronto para sacar', tone: 'green' },
  CANCELLED: { label: 'Cancelado', tone: 'red' },
  EXPIRED: { label: 'Expirado', tone: 'slate' },
};