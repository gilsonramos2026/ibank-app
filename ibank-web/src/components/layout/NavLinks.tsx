import { NavLink } from 'react-router-dom';
import { cn } from '../../lib/format';
import { NAV } from './navItems';

interface NavLinksProps {
  onNavigate?: () => void;
  unread: number;
}

export function NavLinks({ onNavigate, unread }: NavLinksProps) {
  return (
    <nav className="space-y-1">
      {NAV.map(({ to, label, icon: Icon }, index) => (
        <NavLink
          key={`${to}-${index}`}
          to={to}
          end={to === '/'}
          onClick={onNavigate}
          className={({ isActive }) =>
            cn(
              'flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition',
              isActive
                ? 'bg-brand-700 text-white shadow-sm'
                : 'text-slate-600 hover:bg-brand-50 hover:text-brand-700',
            )
          }
        >
          <Icon className="size-5" aria-hidden />
          <span className="flex-1">{label}</span>
          {to === '/messages' && unread > 0 && (
            <span className="rounded-full bg-accent-500 px-2 py-0.5 text-xs font-bold text-white">
              {unread}
            </span>
          )}
        </NavLink>
      ))}
    </nav>
  );
}