import { MapPin } from 'lucide-react';
import { errorMessage } from '../../api/client';
import { Alert, EmptyState, PageLoading } from '../ui';
import { BranchCard, type BranchWithDistance } from './BranchCard';

interface BranchListProps {
  items: BranchWithDistance[];
  isLoading: boolean;
  error: unknown;
}

export function BranchList({ items, isLoading, error }: BranchListProps) {
  if (isLoading) return <PageLoading />;
  if (error) return <Alert kind="error">{errorMessage(error)}</Alert>;
  if (!items.length) {
    return <EmptyState icon={<MapPin />} title="Nada encontrado" text="Tente outra busca." />;
  }

  return (
    <div className="grid gap-3 sm:grid-cols-2">
      {items.map((branch) => (
        <BranchCard key={branch.id} branch={branch} />
      ))}
    </div>
  );
}