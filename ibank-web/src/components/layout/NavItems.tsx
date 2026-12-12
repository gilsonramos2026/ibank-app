import { NavLink } from 'react-router-dom';
import {
  ArrowLeftRight, Banknote, CreditCard, History, LayoutDashboard, MapPin, MessageSquare,
  PiggyBank, Percent, Receipt, Send, Settings, Smartphone, Users, Wallet, type LucideIcon,
} from 'lucide-react';
import { cn } from '../../lib/format';

interface NavItem {
  to: string;
  label: string;
  icon: LucideIcon;
}

const NAV: NavItem[] = [
  { to: '/', label: 'Início', icon: LayoutDashboard },
  { to: '/accounts', label: 'Contas', icon: Wallet },
  { to: '/cards', label: 'Cartões', icon: CreditCard },
  { to: '/transfer', label: 'Transferir', icon: Send },
  { to: '/beneficiaries', label: 'Favorecidos', icon: Users },
  { to: '/exchange', label: 'Câmbio', icon: ArrowLeftRight },
  { to: '/bills', label: 'Pagar contas', icon: Receipt },
  { to: '/topup', label: 'Recarga', icon: Smartphone },
  { to: '/withdraw', label: 'Saque', icon: Banknote },
  { to: '/savings', label: 'Poupança', icon: PiggyBank },
  { to: '/history', label: 'Extrato e relatório', icon: History },
  { to: '/rates', label: 'Taxas e juros', icon: Percent },
  { to: '/branches', label: 'Agências e caixas', icon: MapPin },
  { to: '/messages', label: 'Mensagens', icon: MessageSquare },
  { to: '/settings', label: 'Configurações', icon: Settings },
];

export function NavItems({ onNavigate, unread }: { onNavigate?: () => void; unread: number }) {
  return (
    <nav className="space-y-1">
      {NAV.map(({ to, label, icon: Icon }) => (
        <NavLink
          key={to}
          to={to}
          end={to === '/'}
          onClick={onNavigate}
          className={({ isActive }) =>
            cn(
              'flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition',
              isActive ? 'bg-brand-700 text-white shadow-sm' : 'text-slate-600 hover:bg-brand-50 hover:text-brand-700',
            )
          }
        >
          <Icon className="size-5" aria-hidden />
          <span className="flex-1">{label}</span>
          {to === '/messages' && unread > 0 && (
            <span className="rounded-full bg-accent-500 px-2 py-0.5 text-xs font-bold text-white">{unread}</span>
          )}
        </NavLink>
      ))}
    </nav>
  );
}