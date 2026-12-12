import { useState, type FormEvent } from 'react';
import { Link, Navigate, useLocation } from 'react-router-dom';
import { errorMessage } from '../api/client';
import { Alert, Button, Input } from '../components/ui';
import { AuthShell } from '../components/auth/AuthShell';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const { login, user } = useAuth();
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

  return (
    <AuthShell title="Bem-vindo de volta" subtitle="Entre para acessar suas contas.">
      <form onSubmit={submit} className="space-y-4" noValidate>
        {error && <Alert kind="error">{error}</Alert>}
        <Input label="E-mail" type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        <Input label="Senha" type="password" autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        <div className="text-right">
          <Link to="/forgot-password" className="text-sm font-medium text-brand-700 hover:underline">
            Esqueci minha senha
          </Link>
        </div>
        <Button type="submit" full loading={loading} disabled={!email || !password}>
          Entrar
        </Button>
        <button
          type="button"
          className="w-full rounded-xl border border-dashed border-brand-300 px-4 py-2.5 text-sm text-brand-700 hover:bg-brand-50"
          onClick={() => {
            setEmail('john@ibank.com');
            setPassword('Password@123');
          }}
        >
          Usar conta de demonstração (john@ibank.com)
        </button>
      </form>
      <p className="mt-8 text-center text-sm text-slate-500">
        Ainda não tem conta?{' '}
        <Link to="/register" className="font-semibold text-brand-700 hover:underline">
          Cadastre-se
        </Link>
      </p>
    </AuthShell>
  );
}
