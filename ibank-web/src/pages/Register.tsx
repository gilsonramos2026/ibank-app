import { useState, type ChangeEvent, type FormEvent } from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context';
import type { RegisterFormState } from '../components/register/register.validation';
import { errorMessage } from '../api';
import { AuthShell } from '../components/auth/AuthShell';
import { RegisterForm } from '../components/register/RegisterForm';
import { RegisterFooter } from '../components/register/RegisterFooter';

export default function Register() {
  const { register, user } = useAuth();
  const [form, setForm] = useState<RegisterFormState>({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    confirm: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  if (user) return <Navigate to="/" replace />;

  const set = (k: keyof RegisterFormState) => (e: ChangeEvent<HTMLInputElement>) =>
    setForm((f) => ({ ...f, [k]: e.target.value }));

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
    <AuthShell
      title="Crie sua conta"
      subtitle="Você ganha uma conta em dólar e um cartão de débito na hora."
    >
      <RegisterForm
        form={form}
        error={error}
        loading={loading}
        onFieldChange={set}
        onSubmit={submit}
      />
      <RegisterFooter />
    </AuthShell>
  );
}