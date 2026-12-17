import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { FingerprintPattern, Trash2 } from 'lucide-react';
import { Alert, Button, Card, Input } from './ui';
import { formatDateTime } from '../lib/format';
import { biometricErrorMessage, biometricsSupported, createFingerprint, platformAuthenticatorAvailable } from '../lib/webauthn';
import { biometricsApi } from '../services/auth';
import { errorMessage } from '../api';

/** Configuracoes > Impressao digital: cadastrar, listar e remover aparelhos. */
export function FingerprintCard() {
  const qc = useQueryClient();
  const list = useQuery({ queryKey: ['biometrics'], queryFn: biometricsApi.list, enabled: biometricsSupported() });
  const sensor = useQuery({ queryKey: ['biometrics-sensor'], queryFn: platformAuthenticatorAvailable, staleTime: Infinity });
  const [name, setName] = useState('');
  const [feedback, setFeedback] = useState<{ kind: 'error' | 'success'; text: string } | null>(null);

  const add = useMutation({
    mutationFn: async () => {
      const options = await biometricsApi.registrationOptions();
      const created = await createFingerprint(options);
      return biometricsApi.register({ ...created, deviceName: name.trim() || undefined });
    },
    onSuccess: () => {
      setName('');
      setFeedback({ kind: 'success', text: 'Impressão digital cadastrada! Você já pode entrar e confirmar transferências com ela.' });
      return qc.invalidateQueries({ queryKey: ['biometrics'] });
    },
    onError: (e) => setFeedback({ kind: 'error', text: biometricErrorMessage(e) ?? errorMessage(e) }),
  });
  const remove = useMutation({
    mutationFn: (id: number) => biometricsApi.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['biometrics'] }),
    onError: (e) => setFeedback({ kind: 'error', text: errorMessage(e) }),
  });

  return (
    <Card>
      <h2 className="mb-1 flex items-center gap-2 font-bold"><FingerprintPattern className="size-5 text-brand-700" /> Impressão digital</h2>
      <p className="mb-4 text-sm text-slate-500">
        Entre no app e confirme transferências sem digitar códigos. A digital fica só no seu aparelho — o banco guarda apenas uma chave pública.
      </p>
      {feedback && <Alert kind={feedback.kind} className="mb-4">{feedback.text}</Alert>}

      {!biometricsSupported() ? (
        <Alert kind="info">Este navegador/endereço não permite usar a impressão digital (é preciso HTTPS ou localhost).</Alert>
      ) : (
        <>
          {!!list.data?.length && (
            <ul className="mb-4 divide-y divide-slate-100 rounded-xl ring-1 ring-slate-100">
              {list.data.map((c) => (
                <li key={c.id} className="flex items-center justify-between gap-3 px-4 py-3 text-sm">
                  <span>
                    <span className="font-medium">{c.deviceName}</span>
                    <span className="block text-xs text-slate-500">
                      Cadastrada em {formatDateTime(c.createdAt)}{c.lastUsedAt ? ` · usada em ${formatDateTime(c.lastUsedAt)}` : ''}
                    </span>
                  </span>
                  <button type="button" aria-label={`Remover ${c.deviceName}`} className="text-slate-400 hover:text-rose-600"
                    onClick={() => confirm(`Remover "${c.deviceName}"?`) && remove.mutate(c.id)}>
                    <Trash2 className="size-5" />
                  </button>
                </li>
              ))}
            </ul>
          )}
          {sensor.data === false && (
            <Alert kind="info" className="mb-4">Não encontramos um leitor de digital neste aparelho. Abra o app em um celular ou computador com biometria.</Alert>
          )}
          <div className="space-y-3">
            <Input label="Nome do aparelho (opcional)" placeholder="Meu celular" maxLength={60} value={name} onChange={(e) => setName(e.target.value)} />
            <Button full loading={add.isPending} onClick={() => { setFeedback(null); add.mutate(); }}>
              <FingerprintPattern className="size-4" /> Adicionar impressão digital
            </Button>
          </div>
        </>
      )}
    </Card>
  );
}
