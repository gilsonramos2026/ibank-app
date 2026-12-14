import { formatDate } from '../../lib/format';
import type { Savings } from '../../types/savingsStatus';
import { Alert, Button, Modal } from '../ui';

interface CloseSavingsModalProps {
  saving: Savings | null;
  isSubmitting: boolean;
  onClose: () => void;
  onConfirm: (id: number) => void;
}

export function CloseSavingsModal({
  saving,
  isSubmitting,
  onClose,
  onConfirm,
}: CloseSavingsModalProps) {
  const isEarly = saving ? new Date(saving.maturityDate) > new Date() : false;

  return (
    <Modal open={!!saving} onClose={onClose} title="Resgatar aplicação">
      {saving && (
        <div className="space-y-4">
          {isEarly ? (
            <Alert kind="info">
              Resgatar antes do vencimento ({formatDate(saving.maturityDate)}) paga apenas uma taxa
              reduzida de juros.
            </Alert>
          ) : (
            <Alert kind="success">Aplicação vencida: você recebe o rendimento completo.</Alert>
          )}
          <Button full loading={isSubmitting} onClick={() => onConfirm(saving.id)}>
            Confirmar resgate
          </Button>
        </div>
      )}
    </Modal>
  );
}