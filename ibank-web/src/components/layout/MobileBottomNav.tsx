import { NavLink } from 'react-router-dom';
import { cn } from '../../lib/format';
import { BOTTOM, NAV } from './nav.config';

export function MobileBottomNav() {
  return (
    <nav className="fixed inset-x-0 bottom-0 z-30 grid grid-cols-4 border-t border-slate-200 bg-white pb-[env(safe-area-inset-bottom)] lg:hidden">
      {NAV.filter((n) => BOTTOM.includes(n.to)).map(({ to, label, icon: Icon }) => (
        <NavLink
          key={to}
          to={to}
          end={to === '/'}
          className={({ isActive }) => cn('flex flex-col items-center gap-1 py-2.5 text-[11px] font-medium', isActive ? 'text-brand-700' : 'text-slate-400')}
        >
          <Icon className="size-5" aria-hidden />
          {label.split(' ')[0]}
        </NavLink>
      ))}
    </nav>
  );
}