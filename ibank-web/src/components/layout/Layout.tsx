import { useState } from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { useAuth } from '../../context/AuthContext';
import { messagesApi } from '../../api/messages';
import { Sidebar } from './Sidebar';
import { MobileNav } from './MobileNav';

export default function Layout() {
  const { user, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const location = useLocation();
  const unread = useQuery({ queryKey: ['unread'], queryFn: messagesApi.unread, refetchInterval: 30_000 }).data?.count ?? 0;

  return (
    <div className="min-h-screen lg:flex">
      <Sidebar user={user} unread={unread} onLogout={logout} />

      <div className="flex min-w-0 flex-1 flex-col">
        <MobileNav
          user={user}
          unread={unread}
          open={open}
          onOpen={() => setOpen(true)}
          onClose={() => setOpen(false)}
          onLogout={logout}
        />

        <main key={location.pathname} className="animate-fade-in mx-auto w-full max-w-5xl flex-1 px-4 pb-28 pt-6 sm:px-6 lg:pb-10 lg:pt-10">
          <Outlet />
        </main>
      </div>
    </div>
  );
}