import axios from 'axios';

export const BASE_URL: string = import.meta.env.VITE_API_URL ?? '/api/v1';

export const LOGOUT_EVENT = 'ibank:logout';

export const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});