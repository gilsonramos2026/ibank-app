import { Flame, Droplets, Tv, Wifi, Zap, type LucideIcon } from 'lucide-react';
import type { BillType } from '../../types';

export const ICONS: Record<BillType, LucideIcon> = {
  ELECTRIC: Zap,
  WATER: Droplets,
  INTERNET: Wifi,
  GAS: Flame,
  TV: Tv,
};

export const TYPES: BillType[] = ['ELECTRIC', 'WATER', 'INTERNET', 'GAS', 'TV'];