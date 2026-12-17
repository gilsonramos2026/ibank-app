import type { Language } from './common';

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

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface OtpDispatchResponse {
  message: string;
  devOtp?: string;
  expiresAt: string;
}

export interface BiometricCredential {
  id: number;
  deviceName: string;
  createdAt: string;
  lastUsedAt?: string;
}

export interface RegistrationOptions {
  challenge: string;
  rpId: string;
  rpName: string;
  userHandle: string;
  userName: string;
  userDisplayName: string;
  excludeCredentialIds: string[];
  timeoutMs: number;
}

export interface AssertionOptions {
  challenge: string;
  rpId: string;
  allowCredentialIds: string[];
  timeoutMs: number;
}

/** Resposta do autenticador a um desafio (login ou confirmacao de transferencia). */
export interface AssertionPayload {
  credentialId: string;
  clientDataJSON: string;
  authenticatorData: string;
  signature: string;
}