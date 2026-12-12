import { Link } from 'react-router-dom';

export default function NotFound() {
  return (
    <div className="py-24 text-center">
      <p className="text-7xl font-extrabold text-brand-700">404</p>
      <p className="mt-2 text-slate-500">Página não encontrada.</p>
      <Link to="/" className="mt-6 inline-block rounded-xl bg-brand-700 px-5 py-3 text-sm font-semibold text-white hover:bg-brand-800">Voltar ao início</Link>
    </div>
  );
}
