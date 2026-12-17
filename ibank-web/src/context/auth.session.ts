import type { QueryClient } from '@tanstack/react-query';
import type { AuthResponse, User } from '../types';
import { LOGOUT_EVENT, tokens } from '../api';
import { setLocale } from '../lib/format';


export function applyAuthSession(
  res: AuthResponse,
  queryClient: QueryClient,
  onUserChange: (user: User | null) => void,
) {
  tokens.set(res.accessToken, res.refreshToken);
  queryClient.clear();
  onUserChange(res.user);
}

export function clearAuthSession(
  queryClient: QueryClient,
  onUserChange: (user: User | null) => void,
  clearStoredTokens = true,
) {
  if (clearStoredTokens) {
    tokens.clear();
  }
  queryClient.clear();
  setLocale(undefined);
  onUserChange(null);
}

export function dispatchLogoutEvent() {
  window.dispatchEvent(new Event(LOGOUT_EVENT));
}