import { billLabel } from '../../lib/labels';
import type { BillType } from '../../types';
import { ICONS, TYPES } from './bill.config';

interface BillTypePickerProps {
  selectedType: BillType;
  onSelect: (type: BillType) => void;
}

export function BillTypePicker({ selectedType, onSelect }: BillTypePickerProps) {
  return (
    <div className="mb-6 grid grid-cols-5 gap-2">
      {TYPES.map((t) => {
        const Icon = ICONS[t];
        return (
          <button
            key={t}
            type="button"
            aria-pressed={selectedType === t}
            onClick={() => onSelect(t)}
            className={`flex flex-col items-center gap-1.5 rounded-2xl p-3 text-xs font-medium ring-1 transition ${
              selectedType === t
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