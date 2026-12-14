import { api } from './client';
import type { AuthResponse, OtpDispatchResponse } from '../types';

const data = <T>(promise: Promise<{ data: T }>): Promise<T> =>
  promise.then((res) => res.data);

export const authApi = {
  login: (email: string, password: string) =>
    data<AuthResponse>(api.post('/auth/login', { email, password })),
  register: (body: { fullName: string; email: string; phone?: string; password: string }) =>
    data<AuthResponse>(api.post('/auth/register', body)),
  forgotPassword: (email: string) =>
    data<OtpDispatchResponse>(api.post('/auth/forgot-password', { email })),
  verifyOtp: (email: string, otp: string) =>
    data<{ message: string }>(api.post('/auth/verify-otp', { email, otp })),
  resetPassword: (email: string, otp: string, newPassword: string) =>
    data<{ message: string }>(api.post('/auth/reset-password', { email, otp, newPassword })),
};