import axios, { AxiosError, type InternalAxiosRequestConfig } from "axios";
import type { ApiErrorBody, AuthResponse } from "../types";

export const BASE_URL: string = import.meta.env.VITE_API_URL ?? "/api/v1";
const ACCESS_KEY = "ibank.access";
const REFRESH_KEY = "ibank.refresh";

/** Armazenamento dos tokens (localStorage com try/catch: pode estar bloqueado em modo privado). */
export const tokens = {
  access: () => safeGet(ACCESS_KEY),
  refresh: () => safeGet(REFRESH_KEY),
  set(access: string, refresh: string) {
    safeSet(ACCESS_KEY, access);
    safeSet(REFRESH_KEY, refresh);
  },
  clear() {
    safeRemove(ACCESS_KEY);
    safeRemove(REFRESH_KEY);
  },
};

function safeGet(key: string): string | null {
  try {
    return localStorage.getItem(key);
  } catch {
    return null;
  }
}

function safeSet(key: string, value: string) {
  try {
    localStorage.setItem(key, value);
  } catch {
    /* ignore */
  }
}

function safeRemove(key: string) {
  try {
    localStorage.removeItem(key);
  } catch {
    /* ignore */
  }
}

export const LOGOUT_EVENT = "ibank:logout";

export const api = axios.create({
  baseURL: BASE_URL,
  headers: { "Content-Type": "application/json" },
});

api.interceptors.request.use((config) => {
  const token = tokens.access();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// --- refresh automatico: ao receber 401 tenta renovar o token UMA vez e repete a requisicao ---
let refreshing: Promise<string | null> | null = null;

async function refreshAccessToken(): Promise<string | null> {
  const refresh = tokens.refresh();
  if (!refresh) return null;
  try {
    const { data } = await axios.post<AuthResponse>(
      `${BASE_URL}/auth/refresh`,
      { refreshToken: refresh },
    );
    tokens.set(data.accessToken, data.refreshToken);
    return data.accessToken;
  } catch {
    return null;
  }
}

type RetriableConfig = InternalAxiosRequestConfig & { _retry?: boolean };

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const original = error.config as RetriableConfig | undefined;
    const isAuthCall = original?.url?.startsWith("/auth/");
    if (
      error.response?.status === 401 &&
      original &&
      !original._retry &&
      !isAuthCall
    ) {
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

/** Extrai uma mensagem amigavel de qualquer erro (ApiError do backend, erro de rede, etc.). */
export function errorMessage(error: unknown): string {
  if (axios.isAxiosError<ApiErrorBody>(error)) {
    const body = error.response?.data;
    if (body?.violations?.length) {
      return body.violations.map((v) => `${v.field}: ${v.message}`).join(" • ");
    }
    if (body?.message) return body.message;
    if (!error.response)
      return "Não foi possível conectar ao servidor. Verifique se a API está rodando.";
    return `Erro ${error.response.status}`;
  }
  if (error instanceof Error) return error.message;
  return "Erro inesperado";
}