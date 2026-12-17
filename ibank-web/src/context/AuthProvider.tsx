import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { applyAuthSession, clearAuthSession } from './auth.session';
import type { AuthState, RegisterInput } from './auth.types';
import type { Language, User } from '../types';
import { setLocale } from '../lib/format';
import { LOGOUT_EVENT, tokens } from '../api';
import { authApi, userApi } from '../services/auth';
import { getFingerprintAssertion } from '../lib/webauthn';

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient();
  const [user, setUserState] = useState<User | null>(null);
  const [loading, setLoading] = useState<boolean>(() => !!tokens.access());

  const updateUser = useCallback((u: User | null) => {
    setUserState(u);
    setLocale(u?.language);
  }, []);

  const logout = useCallback(() => {
    clearAuthSession(queryClient, updateUser, true);
  }, [queryClient, updateUser]);

  // Ao abrir o app: se existe token salvo, busca o usuario.
  useEffect(() => {
    if (!tokens.access()) return;
    let cancelled = false;
    userApi
      .me()
      .then((u) => !cancelled && updateUser(u))
      .catch(() => {
        if (!cancelled) {
          tokens.clear();
          updateUser(null);
        }
      })
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, [updateUser]);

  // O interceptor do axios dispara este evento quando nem o refresh token funciona.
  useEffect(() => {
    const onLogout = () => {
      clearAuthSession(queryClient, updateUser, false);
    };
    window.addEventListener(LOGOUT_EVENT, onLogout);
    return () => window.removeEventListener(LOGOUT_EVENT, onLogout);
  }, [queryClient, updateUser]);

  const login = useCallback(
    async (email: string, password: string) => {
      const res = await authApi.login(email, password);
      applyAuthSession(res, queryClient, updateUser);
    },
    [queryClient, updateUser],
  );

  const loginWithFingerprint = useCallback(
    async (email: string) => {
      const options = await authApi.biometricOptions(email);
      const assertion = await getFingerprintAssertion(options);
      const res = await authApi.biometricLogin(assertion);
      applyAuthSession(res, queryClient, updateUser);
    },
    [queryClient, updateUser],
  );

  const register = useCallback(
    async (input: RegisterInput) => {
      const res = await authApi.register(input);
      applyAuthSession(res, queryClient, updateUser);
      try {
        // A interface esta em portugues: ja salva pt como idioma/formatacao preferidos.
        const updatedUser = await userApi.setLanguage('pt' satisfies Language);
        updateUser(updatedUser);
      } catch {
        /* preferencia e opcional */
      }
    },
    [queryClient, updateUser],
  );

  const value = useMemo<AuthState>(
    () => ({ user, loading, login, loginWithFingerprint, register, logout, updateUser }),
    [user, loading, login, loginWithFingerprint, register, logout, updateUser],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth(): AuthState {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside <AuthProvider>');
  return ctx;
}