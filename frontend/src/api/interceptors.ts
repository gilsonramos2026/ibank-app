import axios, { AxiosError, type InternalAxiosRequestConfig } from 'axios';
import type { AuthResponse } from '../types';
import { api, BASE_URL, LOGOUT_EVENT } from './config';
import { tokens } from './tokens';

type RetriableConfig = InternalAxiosRequestConfig & { _retry?: boolean };

// --- refresh automatico: ao receber 401 tenta renovar o token UMA vez e repete a requisicao ---
let refreshing: Promise<string | null> | null = null;

async function refreshAccessToken(): Promise<string | null> {
  const refresh = tokens.refresh();
  if (!refresh) return null;
  try {
    const { data } = await axios.post<AuthResponse>(`${BASE_URL}/auth/refresh`, {
      refreshToken: refresh,
    });
    tokens.set(data.accessToken, data.refreshToken);
    return data.accessToken;
  } catch {
    return null;
  }
}

export function setupInterceptors() {
  api.interceptors.request.use((config) => {
    const token = tokens.access();
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
  });

  api.interceptors.response.use(
    (response) => response,
    async (error: AxiosError) => {
      const original = error.config as RetriableConfig | undefined;
      const isAuthCall = original?.url?.startsWith('/auth/');
      if (error.response?.status === 401 && original && !original._retry && !isAuthCall) {
        original._retry = true;
        refreshing ??= refreshAccessToken().finally(() => {
          refreshing = null;
        });
        const newToken = await refreshing;
        if (newToken) {
          original.headers.Authorization = `Bearer ${newToken}`;
          return api(original);
        }
        tokens.clear();
        window.dispatchEvent(new Event(LOGOUT_EVENT));
      }
      return Promise.reject(error);
    },
  );
}