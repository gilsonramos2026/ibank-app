import { useState, type ComponentProps } from 'react';
import { Button, Card, Input, Select } from '../ui';
import { categoryLabel, txTypeLabel } from '../../lib';

interface AccountOption {
  id: number;
  currency: string;
  accountNumber: string;
}

export interface StatementFilterState {
  page?: number;
  size?: number;
  q?: string;
  accountId?: number;
  type?: string;
  direction?: 'CREDIT' | 'DEBIT' | '' | string;
  category?: string;
  from?: string;
  to?: string;
  [key: string]: unknown;
}

interface StatementFiltersProps {
  filter: StatementFilterState;
  accounts?: AccountOption[];
  onPatch: (patch: Partial<StatementFilterState>) => void;
  onReset: () => void;
}

type FormSubmitEvent = Parameters<NonNullable<ComponentProps<'form'>['onSubmit']>>[0];
type InputChangeEvent = Parameters<NonNullable<ComponentProps<'input'>['onChange']>>[0];
type SelectChangeEvent = Parameters<NonNullable<ComponentProps<'select'>['onChange']>>[0];

export function StatementFilters({
  filter,
  accounts,
  onPatch,
  onReset,
}: StatementFiltersProps) {
  const [q, setQ] = useState(filter.q ?? '');

  const handleSubmit = (e: FormSubmitEvent) => {
    e.preventDefault();
    onPatch({ q: q.trim() || undefined });
  };

  const handleClear = () => {
    setQ('');
    onReset();
  };

  return (
    <Card>
      <form onSubmit={handleSubmit} className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
        <Input
          placeholder="Buscar descrição ou contraparte..."
          value={q}
          onChange={(e: InputChangeEvent) => setQ(e.target.value)}
        />

        <Select
          value={filter.accountId ? String(filter.accountId) : ''}
          onChange={(e: SelectChangeEvent) =>
            onPatch({ accountId: e.target.value ? Number(e.target.value) : undefined })
          }
        >
          <option value="">Todas as contas</option>
          {accounts?.map((a) => (
            <option key={a.id} value={String(a.id)}>
              {a.currency} · {a.accountNumber}
            </option>
          ))}
        </Select>

        <Select
          value={filter.type ?? ''}
          onChange={(e: SelectChangeEvent) =>
            onPatch({ type: e.target.value || undefined })
          }
        >
          <option value="">Todos os tipos</option>
          {Object.entries(txTypeLabel).map(([k, v]) => (
            <option key={k} value={k}>
              {v}
            </option>
          ))}
        </Select>

        <Select
          value={filter.direction ?? ''}
          onChange={(e: SelectChangeEvent) =>
            onPatch({ direction: e.target.value || undefined })
          }
        >
          <option value="">Entradas e saídas</option>
          <option value="CREDIT">Só entradas</option>
          <option value="DEBIT">Só saídas</option>
        </Select>

        <Select
          value={filter.category ?? ''}
          onChange={(e: SelectChangeEvent) =>
            onPatch({ category: e.target.value || undefined })
          }
        >
          <option value="">Todas as categorias</option>
          {Object.entries(categoryLabel).map(([k, v]) => (
            <option key={k} value={k}>
              {v}
            </option>
          ))}
        </Select>

        <Input
          type="date"
          value={filter.from ?? ''}
          onChange={(e: InputChangeEvent) =>
            onPatch({ from: e.target.value || undefined })
          }
        />

        <Input
          type="date"
          value={filter.to ?? ''}
          onChange={(e: InputChangeEvent) =>
            onPatch({ to: e.target.value || undefined })
          }
        />

        <div className="flex items-center gap-2">
          <Button type="submit" className="flex-1">
            Buscar
          </Button>
          <Button type="button" variant="secondary" onClick={handleClear}>
            Limpar filtros
          </Button>
        </div>
      </form>
    </Card>
  );
}