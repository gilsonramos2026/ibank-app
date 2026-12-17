import { Link } from 'react-router-dom';
import { ACTIONS } from './home.actions';

export function QuickActionsGrid() {
  return (
    <section aria-label="Atalhos" className="grid grid-cols-3 gap-3 sm:grid-cols-9">
      {ACTIONS.map(({ to, label, icon: Icon }) => (
        <Link
          key={to}
          to={to}
          className="group flex flex-col items-center gap-2 rounded-2xl bg-white p-3 text-center shadow-sm ring-1 ring-slate-100 transition hover:-translate-y-0.5 hover:ring-brand-300"
        >
          <span className="flex size-11 items-center justify-center rounded-xl bg-brand-50 text-brand-700 group-hover:bg-brand-700 group-hover:text-white">
            <Icon className="size-5" aria-hidden />
          </span>
          <span className="text-xs font-medium text-slate-700">{label}</span>
        </Link>
      ))}
    </section>
  );
}