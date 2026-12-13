import { Landmark, LogOut } from 'lucide-react';
import { initials } from '../../lib/format';
import { NavLinks } from './NavLinks';

interface SidebarUser {
  fullName: string;
  email: string;
}

export function Sidebar({
  user,
  unread,
  onLogout,
}: {
  user: SidebarUser | null | undefined;
  unread: number;
  onLogout: () => void;
}) {
  return (
    <aside className="sticky top-0 hidden h-screen w-72 shrink-0 flex-col border-r border-slate-200 bg-white p-5 lg:flex">
      <div className="mb-8 flex items-center gap-2 px-2 text-brand-800">
        <Landmark className="size-7" aria-hidden />
        <span className="text-2xl font-extrabold tracking-tight">iBank</span>
      </div>
      <div className="-mr-2 flex-1 overflow-y-auto pr-2">
        <NavLinks unread={unread} />
      </div>
      <div className="mt-4 flex items-center gap-3 border-t border-slate-100 pt-4">
        <div className="flex size-10 items-center justify-center rounded-full bg-brand-100 text-sm font-bold text-brand-700">
          {user ? initials(user.fullName) : ''}
        </div>
        <div className="min-w-0 flex-1">
          <p className="truncate text-sm font-semibold">{user?.fullName}</p>
          <p className="truncate text-xs text-slate-500">{user?.email}</p>
        </div>
        <button
          type="button"
          onClick={onLogout}
          aria-label="Sair"
          className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-rose-600"
        >
          <LogOut className="size-5" />
        </button>
      </div>
    </aside>
  );
}