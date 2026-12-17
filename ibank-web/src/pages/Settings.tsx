import { LogOut } from 'lucide-react';
import { LanguageCard, PasswordCard, ProfileCard } from '../components/settings';
import { useAuth } from '../context';
import { Button, PageHeader } from '../components/ui';
import { FingerprintCard } from '../components/FingerprintCard';

export default function Settings() {
  const { user, updateUser, logout } = useAuth();

  if (!user) return null;

  return (
    <div className="mx-auto max-w-xl space-y-6">
      <PageHeader title="Configurações" />
      <ProfileCard user={user} onUpdateUser={updateUser} />
      <LanguageCard currentLanguage={user.language} onUpdateUser={updateUser} />
      <PasswordCard />
      <FingerprintCard />
      <Button variant="danger" full onClick={logout}>
        <LogOut className="size-4" /> Sair da conta
      </Button>
    </div>
  );
}