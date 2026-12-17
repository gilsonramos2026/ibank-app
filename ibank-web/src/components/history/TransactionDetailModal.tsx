import type { Transaction } from '../../types';
import { Amount, DetailRow, Modal } from '../ui';
import { formatDateTime, formatMoney } from '../../lib/format';
import { categoryLabel, txTypeLabel } from '../../lib/labels';

interface TransactionDetailModalProps {
  detail: Transaction | null;
  onClose: () => void;
}

export function TransactionDetailModal({ detail, onClose }: TransactionDetailModalProps) {
  return (
    <Modal open={!!detail} onClose={onClose} title="Detalhes da transação">
      {detail && (
        <dl className="divide-y divide-slate-100">
          <DetailRow label="Valor">
            <Amount
              value={detail.amount}
              currency={detail.currency}
              direction={detail.direction}
            />
          </DetailRow>
          <DetailRow label="Tipo">{txTypeLabel[detail.type]}</DetailRow>
          <DetailRow label="Categoria">{categoryLabel[detail.category]}</DetailRow>
          {detail.description && <DetailRow label="Descrição">{detail.description}</DetailRow>}
          {detail.counterpartName && (
            <DetailRow label="Contraparte">{detail.counterpartName}</DetailRow>
          )}
          {detail.counterpartAccount && (
            <DetailRow label="Conta">{detail.counterpartAccount}</DetailRow>
          )}
          {detail.fee > 0 && (
            <DetailRow label="Taxa">{formatMoney(detail.fee, detail.currency)}</DetailRow>
          )}
          {detail.balanceAfter != null && (
            <DetailRow label="Saldo após">
              {formatMoney(detail.balanceAfter, detail.currency)}
            </DetailRow>
          )}
          <DetailRow label="Data">{formatDateTime(detail.createdAt)}</DetailRow>
          <DetailRow label="Referência">
            <span className="font-mono text-xs">{detail.reference}</span>
          </DetailRow>
        </dl>
      )}
    </Modal>
  );
}