import { PiggyBank } from 'lucide-react';
import { Button, EmptyState } from '../ui';
import { SavingsCard } from './SavingsCard';
import type { Savings } from '../../types/savingsStatus';

interface SavingsListProps {
  items: Savings[];
  onOpenNew: () => void;
  onCloseClick: (saving: Savings) => void;
}

export function SavingsList({ items, onOpenNew, onCloseClick }: SavingsListProps) {
  if (!items.length) {
    return (
      <EmptyState
        icon={<PiggyBank />}
        title="Você ainda não tem aplicações"
        text="Escolha um prazo e veja seu dinheiro render."
        action={<Button onClick={onOpenNew}>Começar a poupar</Button>}
      />
    );
  }

  return (
    <div className="space-y-4">
      {items.map((s) => (
        <SavingsCard key={s.id} saving={s} onCloseClick={onCloseClick} />
      ))}
    </div>
  );
}