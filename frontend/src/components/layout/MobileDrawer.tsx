import { LogOut, X } from 'lucide-react';
import { NavItems } from './NavItems';
import type { User } from '../../types';

interface MobileDrawerProps {
  open: boolean;
  user: User | null;
  unread: number;
  onClose: () => void;
  onLogout: () => void;
}

export function MobileDrawer({ open, user, unread, onClose, onLogout }: MobileDrawerProps) {
  if (!open) return null;

  return (
    <div className="fixed inset-0 z-50 lg:hidden" onClick={onClose}>
      <div className="absolute inset-0 bg-slate-900/50" />
      <div className="animate-fade-in absolute right-0 top-0 h-full w-72 overflow-y-auto bg-white p-5" onClick={(e) => e.stopPropagation()}>
        <div className="mb-4 flex items-center justify-between">
          <p className="font-bold">{user?.fullName}</p>
          <button type="button" onClick={onClose} aria-label="Fechar menu" className="rounded-lg p-1.5 hover:bg-slate-100">
            <X className="size-5" />
          </button>
        </div>
        <NavItems unread={unread} onNavigate={onClose} />
        <button type="button" onClick={onLogout} className="mt-4 flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium text-rose-600 hover:bg-rose-50">
          <LogOut className="size-5" /> Sair
        </button>
      </div>
    </div>
  );
}