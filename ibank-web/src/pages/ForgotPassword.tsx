import { useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2 } from 'lucide-react';
import { authApi } from '../api/endpoints';
import { errorMessage } from '../api/client';
import { Alert, Button, Input } from '../components/ui';
import { AuthShell } from '../components/auth/AuthShell';

type Step = 'email' | 'otp' | 'password' | 'done';

export default function ForgotPassword() {
  const [step, setStep] = useState<Step>('email');
  const [email, setEmail] = useState('');
  const [otp, setOtp] = useState('');
  const [devOtp, setDevOtp] = useState<string | undefined>();
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function run(action: () => Promise<void>) {
    setError('');
    setLoading(true);
    try {
      await action();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  const sendCode = (e?: FormEvent) => {
    e?.preventDefault();
    return run(async () => {
      const res = await authApi.forgotPassword(email.trim());
      setDevOtp(res.devOtp);
      setStep('otp');
    });
  };
  const verify = (e: FormEvent) => {
    e.preventDefault();
    return run(async () => {
      await authApi.verifyOtp(email.trim(), otp);
      setStep('password');
    });
  };
  const reset = (e: FormEvent) => {
    e.preventDefault();
    return run(async () => {
      await authApi.resetPassword(email.trim(), otp, password);
      setStep('done');
    });
  };

  return (
    <AuthShell
      title={step === 'done' ? 'Senha alterada!' : 'Recuperar senha'}
      subtitle={
        step === 'email' ? 'Informe seu e-mail para receber um código de verificação.' :
        step === 'otp' ? `Enviamos um código de 6 dígitos para ${email}.` :
        step === 'password' ? 'Código validado. Escolha sua nova senha.' : undefined
      }
    >
      {error && <Alert kind="error" className="mb-4">{error}</Alert>}

      {step === 'email' && (
        <form onSubmit={sendCode} className="space-y-4">
          <Input label="E-mail" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          <Button type="submit" full loading={loading} disabled={!email}>Enviar código</Button>
        </form>
      )}

      {step === 'otp' && (
        <form onSubmit={verify} className="space-y-4">
          {devOtp && (
            <Alert kind="info">
              Modo de desenvolvimento: o código é <strong className="font-mono">{devOtp}</strong>{' '}
              <button type="button" className="underline" onClick={() => setOtp(devOtp)}>preencher</button>
            </Alert>
          )}
          <Input
            label="Código de verificação"
            inputMode="numeric"
            maxLength={6}
            value={otp}
            onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))}
            className="[&_input]:text-center [&_input]:font-mono [&_input]:text-2xl [&_input]:tracking-[0.5em]"
            autoFocus
          />
          <Button type="submit" full loading={loading} disabled={otp.length !== 6}>Verificar</Button>
          <Button variant="ghost" full onClick={() => sendCode()} disabled={loading}>Reenviar código</Button>
        </form>
      )}

      {step === 'password' && (
        <form onSubmit={reset} className="space-y-4">
          <Input
            label="Nova senha"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            hint="Mínimo 8 caracteres, com letras e números."
            autoComplete="new-password"
          />
          <Button type="submit" full loading={loading} disabled={password.length < 8}>Alterar senha</Button>
        </form>
      )}

      {step === 'done' && (
        <div className="space-y-6 text-center">
          <CheckCircle2 className="mx-auto size-16 text-emerald-500" />
          <p className="text-slate-600">Sua senha foi atualizada. Já pode entrar com a nova senha.</p>
          <Link to="/login" className="inline-block w-full rounded-xl bg-brand-700 px-4 py-3 text-sm font-semibold text-white hover:bg-brand-800">
            Ir para o login
          </Link>
        </div>
      )}

      {step !== 'done' && (
        <p className="mt-8 text-center text-sm">
          <Link to="/login" className="font-medium text-brand-700 hover:underline">Voltar ao login</Link>
        </p>
      )}
    </AuthShell>
  );
}
