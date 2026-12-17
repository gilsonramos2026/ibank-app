import { useState } from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { DesktopSidebar } from './DesktopSidebar';
import { MobileHeader } from './MobileHeader';
import { MobileDrawer } from './MobileDrawer';
import { MobileBottomNav } from './MobileBottomNav';
import { useAuth } from '../../context';
import { messagesApi } from '../../services/dashboard';

export default function Layout() {
  const { user, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const location = useLocation();
  const unread = useQuery({ queryKey: ['unread'], queryFn: messagesApi.unread, refetchInterval: 30_000 }).data?.count ?? 0;

  return (
    <div className="min-h-screen lg:flex">
      <DesktopSidebar user={user} unread={unread} onLogout={logout} />

      <div className="flex min-w-0 flex-1 flex-col">
        <MobileHeader unread={unread} onOpenMenu={() => setOpen(true)} />

        <MobileDrawer open={open} user={user} unread={unread} onClose={() => setOpen(false)} onLogout={logout} />

        <main key={location.pathname} className="animate-fade-in mx-auto w-full max-w-5xl flex-1 px-4 pb-28 pt-6 sm:px-6 lg:pb-10 lg:pt-10">
          <Outlet />
        </main>

        <MobileBottomNav />
      </div>
    </div>
  );
}