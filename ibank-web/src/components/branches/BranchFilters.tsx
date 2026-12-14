import { Search } from 'lucide-react';
import { Input, Tabs } from '../ui';
import type { BranchType } from '../../types/branch';

interface BranchFiltersProps {
  q: string;
  onQChange: (value: string) => void;
  type: BranchType | '';
  onTypeChange: (value: BranchType | '') => void;
}

const BRANCH_TABS: { value: BranchType | ''; label: string }[] = [
  { value: '', label: 'Todos' },
  { value: 'BRANCH', label: 'Agências' },
  { value: 'ATM', label: 'Caixas' },
];

export function BranchFilters({ q, onQChange, type, onTypeChange }: BranchFiltersProps) {
  return (
    <div className="mb-4 flex flex-wrap items-center gap-3">
      <div className="relative min-w-60 flex-1">
        <Search className="pointer-events-none absolute left-3.5 top-3.5 size-4 text-slate-400" aria-hidden />
        <Input
          aria-label="Buscar"
          placeholder="Buscar por nome, rua ou cidade"
          value={q}
          onChange={(e) => onQChange(e.target.value)}
          className="[&_input]:pl-10"
        />
      </div>
      <Tabs<BranchType | ''> value={type} onChange={onTypeChange} tabs={BRANCH_TABS} />
    </div>
  );
}