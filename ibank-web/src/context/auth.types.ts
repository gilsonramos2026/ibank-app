import type { User } from "../types";

export interface RegisterInput {
  fullName: string;
  email: string;
  phone?: string;
  password: string;
}

export interface AuthState {
  user: User | null;
  /** true enquanto valida o token salvo ao abrir o app */
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  /** Entra com a impressao digital (WebAuthn): desafio -> leitura da digital -> tokens. */
  loginWithFingerprint: (email: string) => Promise<void>;
  register: (input: RegisterInput) => Promise<void>;
  logout: () => void;
  updateUser: (user: User | null) => void;
}