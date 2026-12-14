import { Link } from 'react-router-dom';
import {
  ArrowLeftRight,
  Banknote,
  MapPin,
  PiggyBank,
  Receipt,
  Send,
  Smartphone,
  Users,
  type LucideIcon,
} from 'lucide-react';

interface QuickAction {
  to: string;
  label: string;
  icon: LucideIcon;
}

const ACTIONS: QuickAction[] = [
  { to: '/transfer', label: 'Transferir', icon: Send },
  { to: '/bills', label: 'Contas', icon: Receipt },
  { to: '/topup', label: 'Recarga', icon: Smartphone },
  { to: '/withdraw', label: 'Saque', icon: Banknote },
  { to: '/exchange', label: 'Câmbio', icon: ArrowLeftRight },
  { to: '/savings', label: 'Poupança', icon: PiggyBank },
  { to: '/beneficiaries', label: 'Favorecidos', icon: Users },
  { to: '/branches', label: 'Agências', icon: MapPin },
];

export function QuickActionsGrid() {
  return (
    <section aria-label="Atalhos" className="grid grid-cols-4 gap-3 sm:grid-cols-8">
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