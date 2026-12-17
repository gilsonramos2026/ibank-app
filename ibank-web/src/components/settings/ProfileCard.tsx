import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { Alert, Button, Card, Input } from '../ui';
import { initials } from '../../lib/format';
import type { Feedback } from './settings.types';
import type { User } from '../../types';
import { userApi } from '../../services/auth';
import { errorMessage } from '../../api';

interface ProfileCardProps {
  user: User;
  onUpdateUser: (user: User) => void;
}

export function ProfileCard({ user, onUpdateUser }: ProfileCardProps) {
  const [profile, setProfile] = useState({
    fullName: user.fullName ?? '',
    phone: user.phone ?? '',
    avatarUrl: user.avatarUrl ?? '',
  });
  const [profileFb, setProfileFb] = useState<Feedback>(null);

  const saveProfile = useMutation({
    mutationFn: () =>
      userApi.update({
        fullName: profile.fullName.trim(),
        phone: profile.phone.replace(/\D/g, '') || undefined,
        avatarUrl: profile.avatarUrl || undefined,
      }),
    onSuccess: (u) => {
      onUpdateUser(u);
      setProfileFb({ kind: 'success', text: 'Perfil atualizado.' });
    },
    onError: (e) => setProfileFb({ kind: 'error', text: errorMessage(e) }),
  });

  return (
    <Card>
      <div className="mb-5 flex items-center gap-4">
        {user.avatarUrl ? (
          <img src={user.avatarUrl} alt="" className="size-16 rounded-full object-cover" />
        ) : (
          <span className="flex size-16 items-center justify-center rounded-full bg-brand-100 text-xl font-bold text-brand-700">
            {initials(user.fullName)}
          </span>
        )}
        <div>
          <p className="font-bold">{user.fullName}</p>
          <p className="text-sm text-slate-500">{user.email}</p>
        </div>
      </div>
      <form
        className="space-y-4"
        onSubmit={(e) => {
          e.preventDefault();
          setProfileFb(null);
          saveProfile.mutate();
        }}
      >
        {profileFb && <Alert kind={profileFb.kind}>{profileFb.text}</Alert>}
        <Input
          label="Nome completo"
          value={profile.fullName}
          onChange={(e) => setProfile({ ...profile, fullName: e.target.value })}
        />
        <Input
          label="Celular"
          inputMode="tel"
          value={profile.phone}
          onChange={(e) => setProfile({ ...profile, phone: e.target.value })}
        />
        <Input
          label="URL da foto (opcional)"
          type="url"
          value={profile.avatarUrl}
          onChange={(e) => setProfile({ ...profile, avatarUrl: e.target.value })}
        />
        <Button type="submit" loading={saveProfile.isPending} disabled={!profile.fullName.trim()}>
          Salvar perfil
        </Button>
      </form>
    </Card>
  );
}