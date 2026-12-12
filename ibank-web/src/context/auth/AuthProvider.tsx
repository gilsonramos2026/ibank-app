import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { authApi, userApi } from '../../api/endpoints';
import { LOGOUT_EVENT, tokens } from '../../api/client';
import type { Language, User } from '../../types';
import { setLocale } from '../../lib/format';
import type { AuthState, RegisterInput } from './auth.types';
import { AuthContext } from './AuthContext';

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient();
  const [user, setUserState] = useState<User | null>(null);
  const [loading, setLoading] = useState<boolean>(() => !!tokens.access());

  const applyUser = useCallback((u: User | null) => {
    setUserState(u);
    setLocale(u?.language);
  }, []);

  const updateUser = useCallback(
    (u: User) => {
      applyUser(u);
    },
    [applyUser],
  );

  const logout = useCallback(() => {
    tokens.clear();
    queryClient.clear();
    applyUser(null);
  }, [queryClient, applyUser]);

  // Ao abrir o app: se existe token salvo, busca o usuario.
  useEffect(() => {
    if (!tokens.access()) return;
    let cancelled = false;

    userApi
      .me()
      .then((u) => {
        if (!cancelled) applyUser(u);
      })
      .catch(() => {
        if (!cancelled) tokens.clear();
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [applyUser]);

  // O interceptor do axios dispara este evento quando nem o refresh token funciona.
  useEffect(() => {
    const onLogout = () => {
      queryClient.clear();
      applyUser(null);
    };

    window.addEventListener(LOGOUT_EVENT, onLogout);
    return () => window.removeEventListener(LOGOUT_EVENT, onLogout);
  }, [queryClient, applyUser]);

  const login = useCallback(
    async (email: string, password: string) => {
      const res = await authApi.login(email, password);
      tokens.set(res.accessToken, res.refreshToken);
      queryClient.clear();
      applyUser(res.user);
    },
    [queryClient, applyUser],
  );

  const register = useCallback(
    async (input: RegisterInput) => {
      const res = await authApi.register(input);
      tokens.set(res.accessToken, res.refreshToken);
      queryClient.clear();

      let u = res.user;
      try {
        // A interface esta em portugues: ja salva pt como idioma/formatacao preferidos.
        u = await userApi.setLanguage('pt' satisfies Language);
      } catch {
        /* preferencia e opcional */
      }

      applyUser(u);
    },
    [queryClient, applyUser],
  );

  const value = useMemo<AuthState>(
    () => ({ user, loading, login, register, logout, updateUser }),
    [user, loading, login, register, logout, updateUser],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}