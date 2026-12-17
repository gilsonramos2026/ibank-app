import { useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { errorMessage } from '../api';
import { authApi } from '../services/auth';
import { AuthShell } from '../components/auth/AuthShell';
import { Alert } from '../components/ui';
import { DoneStep, EmailStep, OtpStep, PasswordStep } from '../components/forgot-password';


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
        <EmailStep
          email={email}
          loading={loading}
          onEmailChange={setEmail}
          onSubmit={sendCode}
        />
      )}

      {step === 'otp' && (
        <OtpStep
          otp={otp}
          devOtp={devOtp}
          loading={loading}
          onOtpChange={setOtp}
          onSubmit={verify}
          onResend={() => sendCode()}
        />
      )}

      {step === 'password' && (
        <PasswordStep
          password={password}
          loading={loading}
          onPasswordChange={setPassword}
          onSubmit={reset}
        />
      )}

      {step === 'done' && <DoneStep />}

      {step !== 'done' && (
        <p className="mt-8 text-center text-sm">
          <Link to="/login" className="font-medium text-brand-700 hover:underline">Voltar ao login</Link>
        </p>
      )}
    </AuthShell>
  );
}