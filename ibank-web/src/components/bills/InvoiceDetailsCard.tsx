import { formatDate, formatMoney } from "../../lib/format";
import type { Invoice } from "../../types";
import { Alert, Badge, Button, Card, DetailRow, Select } from "../ui";


interface AccountOption {
  id: number;
  accountNumber: string;
  balance: number;
  currency: string;
}

interface InvoiceDetailsCardProps {
  invoice: Invoice;
  eligibleAccounts: AccountOption[];
  selectedAccountId?: number;
  paying: boolean;
  onSelectAccount: (accountId: number) => void;
  onPay: () => void;
}

export function InvoiceDetailsCard({
  invoice,
  eligibleAccounts,
  selectedAccountId,
  paying,
  onSelectAccount,
  onPay,
}: InvoiceDetailsCardProps) {
  return (
    <Card className="mt-4">
      <div className="flex items-center justify-between">
        <h2 className="font-bold">{invoice.provider}</h2>
        {invoice.paid ? <Badge tone="green">Paga</Badge> : <Badge tone="amber">Em aberto</Badge>}
      </div>

      <dl className="divide-y divide-slate-100">
        <DetailRow label="Cliente">{invoice.customerName}</DetailRow>
        {invoice.address && <DetailRow label="Endereço">{invoice.address}</DetailRow>}
        <DetailRow label="Referência">{invoice.period}</DetailRow>
        <DetailRow label="Vencimento">{formatDate(invoice.dueDate)}</DetailRow>
        <DetailRow label="Valor">{formatMoney(invoice.amount, invoice.currency)}</DetailRow>
        <DetailRow label="Taxa">{formatMoney(invoice.fee, invoice.currency)}</DetailRow>
        <DetailRow label="Total">
          <strong className="text-lg">{formatMoney(invoice.total, invoice.currency)}</strong>
        </DetailRow>
      </dl>

      {!invoice.paid && (
        <div className="mt-4 space-y-3">
          {eligibleAccounts.length === 0 ? (
            <Alert kind="info">
              Você não tem conta em {invoice.currency} para pagar esta fatura.
            </Alert>
          ) : (
            <Select
              label="Pagar com"
              value={selectedAccountId ?? ''}
              onChange={(e) => onSelectAccount(Number(e.target.value))}
            >
              {eligibleAccounts.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.accountNumber} · {formatMoney(a.balance, a.currency)}
                </option>
              ))}
            </Select>
          )}
          <Button
            full
            loading={paying}
            disabled={!selectedAccountId}
            onClick={onPay}
          >
            Pagar {formatMoney(invoice.total, invoice.currency)}
          </Button>
        </div>
      )}
    </Card>
  );
}