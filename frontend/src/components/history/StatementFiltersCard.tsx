import type { FormEvent } from 'react';
import type {
  Direction,
  TransactionCategory,
  TransactionFilter,
  TransactionType,
} from '../../types';
import { Button, Card, Input, Select } from '../ui';
import { categoryLabel, txTypeLabel } from '../../lib/labels';

interface AccountOption {
  id: number;
  currency: string;
  accountNumber: string;
}

interface StatementFiltersCardProps {
  accounts?: AccountOption[];
  filter: TransactionFilter;
  q: string;
  onQChange: (value: string) => void;
  onPatchFilter: (patch: Partial<TransactionFilter>) => void;
  onClearFilters: () => void;
  onSubmit: (e: FormEvent) => void;
}

export function StatementFiltersCard({
  accounts,
  filter,
  q,
  onQChange,
  onPatchFilter,
  onClearFilters,
  onSubmit,
}: StatementFiltersCardProps) {
  return (
    <Card className="mb-4">
      <form className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3" onSubmit={onSubmit}>
        <Input
          aria-label="Buscar"
          placeholder="Buscar descrição ou nome"
          value={q}
          onChange={(e) => onQChange(e.target.value)}
        />
        <Select
          aria-label="Conta"
          value={filter.accountId ?? ''}
          onChange={(e) =>
            onPatchFilter({ accountId: e.target.value ? Number(e.target.value) : undefined })
          }
        >
          <option value="">Todas as contas</option>
          {accounts?.map((a) => (
            <option key={a.id} value={a.id}>
              {a.currency} · {a.accountNumber}
            </option>
          ))}
        </Select>
        <Select
          aria-label="Tipo"
          value={filter.type ?? ''}
          onChange={(e) => onPatchFilter({ type: (e.target.value as TransactionType) || undefined })}
        >
          <option value="">Todos os tipos</option>
          {Object.entries(txTypeLabel).map(([k, v]) => (
            <option key={k} value={k}>
              {v}
            </option>
          ))}
        </Select>
        <Select
          aria-label="Direção"
          value={filter.direction ?? ''}
          onChange={(e) =>
            onPatchFilter({ direction: (e.target.value as Direction) || undefined })
          }
        >
          <option value="">Entradas e saídas</option>
          <option value="CREDIT">Só entradas</option>
          <option value="DEBIT">Só saídas</option>
        </Select>
        <Select
          aria-label="Categoria"
          value={filter.category ?? ''}
          onChange={(e) =>
            onPatchFilter({ category: (e.target.value as TransactionCategory) || undefined })
          }
        >
          <option value="">Todas as categorias</option>
          {Object.entries(categoryLabel).map(([k, v]) => (
            <option key={k} value={k}>
              {v}
            </option>
          ))}
        </Select>
        <div className="grid grid-cols-2 gap-2">
          <Input
            aria-label="De"
            type="date"
            value={filter.from ?? ''}
            onChange={(e) => onPatchFilter({ from: e.target.value || undefined })}
          />
          <Input
            aria-label="Até"
            type="date"
            value={filter.to ?? ''}
            onChange={(e) => onPatchFilter({ to: e.target.value || undefined })}
          />
        </div>
        <div className="flex gap-2 sm:col-span-2 lg:col-span-3">
          <Button type="submit" variant="secondary">
            Buscar
          </Button>
          <Button type="button" variant="ghost" onClick={onClearFilters}>
            Limpar filtros
          </Button>
        </div>
      </form>
    </Card>
  );
}