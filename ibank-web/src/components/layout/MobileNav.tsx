import { NavLink } from 'react-router-dom';
import { Landmark, LogOut, Menu, X } from 'lucide-react';
import { cn } from '../../lib/format';
import { BOTTOM, NAV } from './navItems';
import { NavLinks } from './NavLinks';

interface MobileNavProps {
  userName?: string;
  unread: number;
  open: boolean;
  onOpen: () => void;
  onClose: () => void;
  onLogout: () => void;
}

export function MobileTopbar({
  unread,
  onOpen,
}: {
  unread: number;
  onOpen: () => void;
}) {
  return (
    <header className="sticky top-0 z-30 flex items-center justify-between bg-brand-700 px-4 py-3 text-white lg:hidden">
      <div className="flex items-center gap-2">
        <Landmark className="size-6" aria-hidden />
        <span className="text-lg font-extrabold">iBank</span>
      </div>
      <button
        type="button"
        onClick={onOpen}
        aria-label="Abrir menu"
        className="relative rounded-lg p-2 hover:bg-white/10"
      >
        <Menu className="size-6" />
        {unread > 0 && <span className="absolute right-1 top-1 size-2.5 rounded-full bg-accent-400" />}
      </button>
    </header>
  );
}

export function MobileDrawer({
  userName,
  unread,
  open,
  onClose,
  onLogout,
}: Omit<MobileNavProps, 'onOpen'>) {
  if (!open) return null;

  return (
    <div className="fixed inset-0 z-50 lg:hidden" onClick={onClose}>
      <div className="absolute inset-0 bg-slate-900/50" />
      <div
        className="animate-fade-in absolute right-0 top-0 h-full w-72 overflow-y-auto bg-white p-5"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="mb-4 flex items-center justify-between">
          <p className="font-bold">{userName}</p>
          <button
            type="button"
            onClick={onClose}
            aria-label="Fechar menu"
            className="rounded-lg p-1.5 hover:bg-slate-100"
          >
            <X className="size-5" />
          </button>
        </div>
        <NavLinks unread={unread} onNavigate={onClose} />
        <button
          type="button"
          onClick={onLogout}
          className="mt-4 flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium text-rose-600 hover:bg-rose-50"
        >
          <LogOut className="size-5" /> Sair
        </button>
      </div>
    </div>
  );
}

export function MobileBottomNav() {
  return (
    <nav className="fixed inset-x-0 bottom-0 z-30 grid grid-cols-4 border-t border-slate-200 bg-white pb-[env(safe-area-inset-bottom)] lg:hidden">
      {NAV.filter((n) => BOTTOM.includes(n.to)).map(({ to, label, icon: Icon }) => (
        <NavLink
          key={to}
          to={to}
          end={to === '/'}
          className={({ isActive }) =>
            cn(
              'flex flex-col items-center gap-1 py-2.5 text-[11px] font-medium',
              isActive ? 'text-brand-700' : 'text-slate-400',
            )
          }
        >
          <Icon className="size-5" aria-hidden />
          {label.split(' ')[0]}
        </NavLink>
      ))}
    </nav>
  );
}