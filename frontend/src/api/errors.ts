import axios from 'axios';
import type { ApiErrorBody } from '../types';

/** Extrai uma mensagem amigavel de qualquer erro (ApiError do backend, erro de rede, etc.). */
export function errorMessage(error: unknown): string {
  if (axios.isAxiosError<ApiErrorBody>(error)) {
    const body = error.response?.data;
    if (body?.violations?.length) {
      return body.violations.map((v) => `${v.field}: ${v.message}`).join(' • ');
    }
    if (body?.message) return body.message;
    if (!error.response) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }
    return `Erro ${error.response.status}`;
  }
  if (error instanceof Error) return error.message;
  return 'Erro inesperado';
}