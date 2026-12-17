import type { FormEvent } from 'react';
import { Alert, Button, Card, Input } from '../../components/ui';
import { demoBillCodes } from '../../lib/labels';
import type { BillType } from '../../types';

interface BillLookupFormProps {
  type: BillType;
  code: string;
  error: string;
  loading: boolean;
  onCodeChange: (code: string) => void;
  onSubmit: (e: FormEvent) => void;
}

export function BillLookupForm({ type, code, error, loading, onCodeChange, onSubmit }: BillLookupFormProps) {
  return (
    <Card>
      <form className="space-y-4" onSubmit={onSubmit}>
        {error && <Alert kind="error">{error}</Alert>}
        <Input
          label="Código do cliente"
          value={code}
          onChange={(e) => onCodeChange(e.target.value.toUpperCase())}
          hint={
            <>
              Para testar use{' '}
              <button type="button" className="font-mono underline" onClick={() => onCodeChange(demoBillCodes[type])}>
                {demoBillCodes[type]}
              </button>
            </>
          }
        />
        <Button type="submit" variant="secondary" full loading={loading} disabled={code.trim().length < 4}>
          Consultar fatura
        </Button>
      </form>
    </Card>
  );
}