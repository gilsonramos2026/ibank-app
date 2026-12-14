import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { errorMessage } from '../../api/client';
import { Alert, Button, Card, Input, Select } from '../ui';
import { initials } from '../../lib/format';
import type { Language, User } from '../../types';
import { userApi } from '../../api';

type Feedback = { kind: 'error' | 'success'; text: string } | null;

type ProfileCardProps = {
  user: User;
  onUserUpdated: (user: User) => void;
};

export function ProfileCard({ user, onUserUpdated }: ProfileCardProps) {
  const [profile, setProfile] = useState({
    fullName: user.fullName ?? '',
    phone: user.phone ?? '',
    avatarUrl: user.avatarUrl ?? '',
  });
  const [feedback, setFeedback] = useState<Feedback>(null);

  const saveProfile = useMutation({
    mutationFn: () =>
      userApi.update({
        fullName: profile.fullName.trim(),
        phone: profile.phone.replace(/\D/g, '') || undefined,
        avatarUrl: profile.avatarUrl.trim() || undefined,
      }),
    onSuccess: (updated) => {
      onUserUpdated(updated);
      setFeedback({ kind: 'success', text: 'Perfil atualizado.' });
    },
    onError: (e) => setFeedback({ kind: 'error', text: errorMessage(e) }),
  });

  const language = useMutation({
    mutationFn: (lang: Language) => userApi.setLanguage(lang),
    onSuccess: (updated) => {
      onUserUpdated(updated);
      setFeedback({ kind: 'success', text: 'Idioma atualizado.' });
    },
    onError: (e) => setFeedback({ kind: 'error', text: errorMessage(e) }),
  });

  return (
    <div className="space-y-6">
      <Card>
        <div className="mb-5 flex items-center gap-4">
          {user.avatarUrl ? (
            <img
              src={user.avatarUrl}
              alt={user.fullName}
              className="size-16 rounded-full object-cover"
            />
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
            setFeedback(null);
            saveProfile.mutate();
          }}
        >
          {feedback && <Alert kind={feedback.kind}>{feedback.text}</Alert>}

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

          <Button
            type="submit"
            loading={saveProfile.isPending}
            disabled={!profile.fullName.trim()}
          >
            Salvar perfil
          </Button>
        </form>
      </Card>

      <Card>
        <Select
          label="Idioma e formatação de valores/datas"
          value={user.language}
          disabled={language.isPending}
          onChange={(e) => {
            setFeedback(null);
            language.mutate(e.target.value as Language);
          }}
          hint="Salvo na sua conta. Define o formato de moedas e datas em todo o app."
        >
          <option value="pt">Português (Brasil)</option>
          <option value="en">English (US)</option>
          <option value="es">Español</option>
        </Select>
      </Card>
    </div>
  );
}