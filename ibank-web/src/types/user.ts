export type Language = 'en' | 'pt' | 'es';

export interface User {
  id: number;
  fullName: string;
  email: string;
  phone?: string;
  avatarUrl?: string;
  language: Language;
  role: string;
  createdAt: string;
}