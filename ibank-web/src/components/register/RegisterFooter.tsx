import { Link } from 'react-router-dom';

export function RegisterFooter() {
  return (
    <p className="mt-8 text-center text-sm text-slate-500">
      Já tem conta?{' '}
      <Link to="/login" className="font-semibold text-brand-700 hover:underline">
        Entrar
      </Link>
    </p>
  );
}