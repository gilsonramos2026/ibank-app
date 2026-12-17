import { Link } from 'react-router-dom';

export function LoginFooter() {
  return (
    <p className="mt-8 text-center text-sm text-slate-500">
      Ainda não tem conta?{' '}
      <Link to="/register" className="font-semibold text-brand-700 hover:underline">
        Cadastre-se
      </Link>
    </p>
  );
}