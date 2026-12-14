import { Flame, Droplets, Tv, Wifi, Zap, type LucideIcon } from 'lucide-react';
import type { BillType } from '../../types';
import { billLabel } from '../../lib';

const ICONS: Record<BillType, LucideIcon> = {
  ELECTRIC: Zap,
  WATER: Droplets,
  INTERNET: Wifi,
  GAS: Flame,
  TV: Tv,
};

const TYPES: BillType[] = ['ELECTRIC', 'WATER', 'INTERNET', 'GAS', 'TV'];

interface BillTypeSelectorProps {
  value: BillType;
  onChange: (type: BillType) => void;
}

export function BillTypeSelector({ value, onChange }: BillTypeSelectorProps) {
  return (
    <div className="mb-6 grid grid-cols-5 gap-2">
      {TYPES.map((t) => {
        const Icon = ICONS[t];
        const active = value === t;

        return (
          <button
            key={t}
            type="button"
            aria-pressed={active}
            onClick={() => onChange(t)}
            className={`flex flex-col items-center gap-1.5 rounded-2xl p-3 text-xs font-medium ring-1 transition ${
              active
                ? 'bg-brand-700 text-white ring-brand-700'
                : 'bg-white text-slate-600 ring-slate-200 hover:ring-brand-300'
            }`}
          >
            <Icon className="size-6" aria-hidden />
            {billLabel[t]}
          </button>
        );
      })}
    </div>
  );
}