import { LogOut } from 'lucide-react';
import { Button, PageHeader } from '../components/ui';
import { ProfileCard } from '../components/settings/ProfileCard';
import { PasswordCard } from '../components/settings/PasswordCard';
import { useAuth } from '../context/auth';

export default function Settings() {
  const { user, updateUser, logout } = useAuth();

  if (!user) return null;

  return (
    <div className="mx-auto max-w-xl space-y-6">
      <PageHeader title="Configurações" />

      <ProfileCard user={user} onUserUpdated={updateUser} />
      <PasswordCard />

      <Button variant="danger" full onClick={logout}>
        <LogOut className="size-4" /> Sair da conta
      </Button>
    </div>
  );
}