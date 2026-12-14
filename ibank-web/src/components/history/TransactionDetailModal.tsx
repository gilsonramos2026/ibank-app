import { categoryLabel, txTypeLabel } from '../../lib';
import { formatDateTime, formatMoney } from '../../lib/format';
import { Amount, DetailRow, Modal } from '../ui';

type TxTypeKey = keyof typeof txTypeLabel;
type CategoryKey = keyof typeof categoryLabel;

export interface TransactionDetailData {
  id: number | string;
  type: TxTypeKey | string;
  category: CategoryKey | string;
  amount: number;
  fee: number;
  currency: string;
  description?: string | null;
  counterpartName?: string | null;
  counterpartAccount?: string | null;
  balanceAfter?: number | null;
  createdAt: string;
  reference: string;
}

interface TransactionDetailModalProps {
  transaction: TransactionDetailData | null;
  onClose: () => void;
}

export function TransactionDetailModal({
  transaction,
  onClose,
}: TransactionDetailModalProps) {
  const typeText = transaction
    ? (txTypeLabel[transaction.type as TxTypeKey] ?? String(transaction.type))
    : '';
  const categoryText = transaction
    ? (categoryLabel[transaction.category as CategoryKey] ?? String(transaction.category))
    : '';

  return (
    <Modal open={Boolean(transaction)} onClose={onClose} title="Detalhes da transação">
      {transaction && (
        <div className="space-y-3 text-sm">
          <div className="flex items-center justify-between border-b border-slate-100 pb-3">
            <div>
              <p className="font-semibold text-slate-900">{typeText}</p>
              <p className="text-xs text-slate-500">{categoryText}</p>
            </div>
            <Amount value={transaction.amount} currency={transaction.currency} />
          </div>

          {transaction.description && (
            <DetailRow label="Descrição">{transaction.description}</DetailRow>
          )}
          {transaction.counterpartName && (
            <DetailRow label="Contraparte">{transaction.counterpartName}</DetailRow>
          )}
          {transaction.counterpartAccount && (
            <DetailRow label="Conta contraparte">{transaction.counterpartAccount}</DetailRow>
          )}
          {transaction.fee > 0 && (
            <DetailRow label="Tarifa">
              {formatMoney(transaction.fee, transaction.currency)}
            </DetailRow>
          )}
          {transaction.balanceAfter != null && (
            <DetailRow label="Saldo após">
              {formatMoney(transaction.balanceAfter, transaction.currency)}
            </DetailRow>
          )}
          <DetailRow label="Data">{formatDateTime(transaction.createdAt)}</DetailRow>
          <DetailRow label="Referência">{transaction.reference}</DetailRow>
        </div>
      )}
    </Modal>
  );
}