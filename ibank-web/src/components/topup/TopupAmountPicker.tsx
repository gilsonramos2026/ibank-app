import { Input } from "../ui";

const AMOUNTS = [10, 20, 50, 100];

interface TopupAmountPickerProps {
  amount: string;
  onChange: (value: string) => void;
}

export function TopupAmountPicker({ amount, onChange }: TopupAmountPickerProps) {
  return (
    <div>
      <p className="mb-1.5 text-sm font-medium text-slate-700">Valor</p>
      <div className="grid grid-cols-4 gap-2">
        {AMOUNTS.map((v) => {
          const active = Number(amount) === v;
          return (
            <button
              key={v}
              type="button"
              aria-pressed={active}
              onClick={() => onChange(String(v))}
              className={`rounded-xl py-2.5 text-sm font-semibold ring-1 ${
                active
                  ? 'bg-brand-700 text-white ring-brand-700'
                  : 'bg-white ring-slate-200 hover:ring-brand-300'
              }`}
            >
              {v}
            </button>
          );
        })}
      </div>
      <Input
        aria-label="Outro valor"
        className="mt-2"
        type="number"
        min="1"
        max="500"
        step="1"
        value={amount}
        onChange={(e) => onChange(e.target.value)}
        hint="Entre 1 e 500"
      />
    </div>
  );
}