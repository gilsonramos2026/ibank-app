import { Landmark, Menu } from 'lucide-react';

interface MobileHeaderProps {
  unread: number;
  onOpenMenu: () => void;
}

export function MobileHeader({ unread, onOpenMenu }: MobileHeaderProps) {
  return (
    <header className="sticky top-0 z-30 flex items-center justify-between bg-brand-700 px-4 py-3 text-white lg:hidden">
      <div className="flex items-center gap-2">
        <Landmark className="size-6" aria-hidden />
        <span className="text-lg font-extrabold">iBank</span>
      </div>
      <button type="button" onClick={onOpenMenu} aria-label="Abrir menu" className="relative rounded-lg p-2 hover:bg-white/10">
        <Menu className="size-6" />
        {unread > 0 && <span className="absolute right-1 top-1 size-2.5 rounded-full bg-accent-400" />}
      </button>
    </header>
  );
}