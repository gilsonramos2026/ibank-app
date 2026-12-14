import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { errorMessage } from '../../api/client';
import { Alert, Button, Card, Input } from '../ui';
import { userApi } from '../../api';

type Feedback = { kind: 'error' | 'success'; text: string } | null;

export function PasswordCard() {
  const [pw, setPw] = useState({ current: '', next: '', confirm: '' });
  const [feedback, setFeedback] = useState<Feedback>(null);

  const changePw = useMutation({
    mutationFn: () => userApi.changePassword(pw.current, pw.next),
    onSuccess: () => {
      setPw({ current: '', next: '', confirm: '' });
      setFeedback({ kind: 'success', text: 'Senha alterada com sucesso.' });
    },
    onError: (e) => setFeedback({ kind: 'error', text: errorMessage(e) }),
  });

  const pwOk = Boolean(pw.current && pw.next.length >= 8 && pw.next === pw.confirm);

  return (
    <Card>
      <h2 className="mb-4 font-bold">Alterar senha</h2>
      <form
        className="space-y-4"
        onSubmit={(e) => {
          e.preventDefault();
          setFeedback(null);
          changePw.mutate();
        }}
      >
        {feedback && <Alert kind={feedback.kind}>{feedback.text}</Alert>}

        <Input
          label="Senha atual"
          type="password"
          autoComplete="current-password"
          value={pw.current}
          onChange={(e) => setPw({ ...pw, current: e.target.value })}
        />
        <Input
          label="Nova senha"
          type="password"
          autoComplete="new-password"
          value={pw.next}
          onChange={(e) => setPw({ ...pw, next: e.target.value })}
          hint="Mínimo 8 caracteres, com letras e números."
        />
        <Input
          label="Confirmar nova senha"
          type="password"
          autoComplete="new-password"
          value={pw.confirm}
          onChange={(e) => setPw({ ...pw, confirm: e.target.value })}
          error={pw.confirm && pw.confirm !== pw.next ? 'As senhas não conferem.' : undefined}
        />

        <Button type="submit" loading={changePw.isPending} disabled={!pwOk}>
          Alterar senha
        </Button>
      </form>
    </Card>
  );
}