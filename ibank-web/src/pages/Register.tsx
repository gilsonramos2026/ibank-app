import { useState, type FormEvent } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { errorMessage } from '../api/client';
import { Alert, Button, Input } from '../components/ui';
import { AuthShell } from '../components/auth/AuthShell';
import { useAuth } from '../context/auth/useAuth';

const PASSWORD_RULE = /^(?=.*[A-Za-z])(?=.*\d).{8,72}$/;

export default function Register() {
  const { register, user } = useAuth();
  const [form, setForm] = useState({ fullName: '', email: '', phone: '', password: '', confirm: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  if (user) return <Navigate to="/" replace />;

  const set = (k: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) => setForm((f) => ({ ...f, [k]: e.target.value }));
  const passwordError = form.password && !PASSWORD_RULE.test(form.password) ? 'Mínimo 8 caracteres, com letras e números.' : undefined;
  const confirmError = form.confirm && form.confirm !== form.password ? 'As senhas não conferem.' : undefined;
  const valid = form.fullName.trim() && form.email && PASSWORD_RULE.test(form.password) && form.password === form.confirm;

  async function submit(e: FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await register({
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        phone: form.phone.replace(/\D/g, '') || undefined,
        password: form.password,
      });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <AuthShell title="Crie sua conta" subtitle="Você ganha uma conta em dólar e um cartão de débito na hora.">
      <form onSubmit={submit} className="space-y-4" noValidate>
        {error && <Alert kind="error">{error}</Alert>}
        <Input label="Nome completo" value={form.fullName} onChange={set('fullName')} autoComplete="name" required />
        <Input label="E-mail" type="email" value={form.email} onChange={set('email')} autoComplete="email" required />
        <Input label="Celular (opcional)" inputMode="tel" value={form.phone} onChange={set('phone')} placeholder="5511988887777" autoComplete="tel" />
        <Input label="Senha" type="password" value={form.password} onChange={set('password')} error={passwordError} autoComplete="new-password" required />
        <Input label="Confirmar senha" type="password" value={form.confirm} onChange={set('confirm')} error={confirmError} autoComplete="new-password" required />
        <Button type="submit" full loading={loading} disabled={!valid}>
          Criar conta
        </Button>
      </form>
      <p className="mt-8 text-center text-sm text-slate-500">
        Já tem conta?{' '}
        <Link to="/login" className="font-semibold text-brand-700 hover:underline">
          Entrar
        </Link>
      </p>
    </AuthShell>
  );
}
