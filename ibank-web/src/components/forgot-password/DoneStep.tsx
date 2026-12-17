import { Link } from 'react-router-dom';
import { CheckCircle2 } from 'lucide-react';

export function DoneStep() {
  return (
    <div className="space-y-6 text-center">
      <CheckCircle2 className="mx-auto size-16 text-emerald-500" />
      <p className="text-slate-600">Sua senha foi atualizada. Já pode entrar com a nova senha.</p>
      <Link
        to="/login"
        className="inline-block w-full rounded-xl bg-brand-700 px-4 py-3 text-sm font-semibold text-white hover:bg-brand-800"
      >
        Ir para o login
      </Link>
    </div>
  );
}