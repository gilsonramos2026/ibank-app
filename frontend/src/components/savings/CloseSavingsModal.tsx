import type { Savings as SavingsDto } from '../../types';
import { Alert, Button, Modal } from '../../components/ui';
import { formatDate } from '../../lib/format';

interface CloseSavingsModalProps {
  saving: SavingsDto | null;
  submitting: boolean;
  onClose: () => void;
  onConfirm: (id: number) => void;
}

export function CloseSavingsModal({
  saving: closing,
  submitting,
  onClose,
  onConfirm,
}: CloseSavingsModalProps) {
  return (
    <Modal open={!!closing} onClose={onClose} title="Resgatar aplicação">
      {closing && (
        <div className="space-y-4">
          {new Date(closing.maturityDate) > new Date() ? (
            <Alert kind="info">
              Resgatar antes do vencimento ({formatDate(closing.maturityDate)}) paga apenas uma taxa reduzida de juros.
            </Alert>
          ) : (
            <Alert kind="success">
              Aplicação vencida: você recebe o rendimento completo.
            </Alert>
          )}
          <Button full loading={submitting} onClick={() => onConfirm(closing.id)}>
            Confirmar resgate
          </Button>
        </div>
      )}
    </Modal>
  );
}