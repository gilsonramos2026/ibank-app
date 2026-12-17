import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { Alert, Card, Select } from '../ui';
import type { Feedback } from './settings.types';
import type { Language, User } from '../../types';
import { userApi } from '../../services/auth';
import { errorMessage } from '../../api';

interface LanguageCardProps {
  currentLanguage: Language;
  onUpdateUser: (user: User) => void;
}

export function LanguageCard({ currentLanguage, onUpdateUser }: LanguageCardProps) {
  const [fb, setFb] = useState<Feedback>(null);

  const language = useMutation({
    mutationFn: (l: Language) => userApi.setLanguage(l),
    onSuccess: (u) => {
      setFb(null);
      onUpdateUser(u);
    },
    onError: (e) => setFb({ kind: 'error', text: errorMessage(e) }),
  });

  return (
    <Card className="space-y-4">
      {fb && <Alert kind={fb.kind}>{fb.text}</Alert>}
      <Select
        label="Idioma e formatação de valores/datas"
        value={currentLanguage}
        onChange={(e) => language.mutate(e.target.value as Language)}
        hint="Salvo na sua conta. Define o formato de moedas e datas em todo o app."
      >
        <option value="pt">Português (Brasil)</option>
        <option value="en">English (US)</option>
        <option value="es">Español</option>
      </Select>
    </Card>
  );
}