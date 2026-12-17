import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { Alert, Button, Card, Input } from '../ui';
import type { Feedback } from './settings.types';
import { userApi } from '../../services/auth';
import { errorMessage } from '../../api';

export function PasswordCard() {
  const [pw, setPw] = useState({ current: '', next: '', confirm: '' });
  const [pwFb, setPwFb] = useState<Feedback>(null);

  const changePw = useMutation({
    mutationFn: () => userApi.changePassword(pw.current, pw.next),
    onSuccess: () => {
      setPw({ current: '', next: '', confirm: '' });
      setPwFb({ kind: 'success', text: 'Senha alterada com sucesso.' });
    },
    onError: (e) => setPwFb({ kind: 'error', text: errorMessage(e) }),
  });

  const pwOk = pw.current && pw.next.length >= 8 && pw.next === pw.confirm;

  return (
    <Card>
      <h2 className="mb-4 font-bold">Alterar senha</h2>
      <form
        className="space-y-4"
        onSubmit={(e) => {
          e.preventDefault();
          setPwFb(null);
          changePw.mutate();
        }}
      >
        {pwFb && <Alert kind={pwFb.kind}>{pwFb.text}</Alert>}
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