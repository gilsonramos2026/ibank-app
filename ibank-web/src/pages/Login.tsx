import { useState, type FormEvent } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context';
import { errorMessage } from '../api';
import { biometricErrorMessage } from '../lib/webauthn';
import { AuthShell } from '../components/auth/AuthShell';
import { LoginFooter, LoginForm } from '../components/login';


export default function Login() {
  const { login, loginWithFingerprint, user } = useAuth();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const from = (location.state as { from?: string } | null)?.from ?? '/';
  if (user) return <Navigate to={from} replace />;

  async function submit(e: FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(email.trim(), password);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  async function fingerprint() {
    setError('');
    setLoading(true);
    try {
      await loginWithFingerprint(email.trim());
    } catch (err) {
      setError(biometricErrorMessage(err) ?? errorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <AuthShell title="Bem-vindo de volta" subtitle="Entre para acessar suas contas.">
      <LoginForm
        email={email}
        password={password}
        error={error}
        loading={loading}
        onEmailChange={setEmail}
        onPasswordChange={setPassword}
        onSubmit={submit}
        onFingerprint={fingerprint}
        onFillDemo={() => {
          setEmail('john@ibank.com');
          setPassword('Password@123');
        }}
      />
      <LoginFooter />
    </AuthShell>
  );
}