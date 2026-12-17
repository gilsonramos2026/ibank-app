import { api } from '../api';
import type {
  AssertionOptions,
  AssertionPayload,
  AuthResponse,
  BiometricCredential,
  Language,
  OtpDispatchResponse,
  RegistrationOptions,
  Transfer,
  User,
} from '../types';
import { extractData } from './http';

export const authApi = {
  login: (email: string, password: string) =>
    extractData<AuthResponse>(api.post('/auth/login', { email, password })),
  register: (body: { fullName: string; email: string; phone?: string; password: string }) =>
    extractData<AuthResponse>(api.post('/auth/register', body)),
  forgotPassword: (email: string) =>
    extractData<OtpDispatchResponse>(api.post('/auth/forgot-password', { email })),
  verifyOtp: (email: string, otp: string) =>
    extractData<{ message: string }>(api.post('/auth/verify-otp', { email, otp })),
  resetPassword: (email: string, otp: string, newPassword: string) =>
    extractData<{ message: string }>(api.post('/auth/reset-password', { email, otp, newPassword })),
  biometricOptions: (email: string) =>
    extractData<AssertionOptions>(api.post('/auth/biometric/options', { email })),
  biometricLogin: (assertion: AssertionPayload) =>
    extractData<AuthResponse>(api.post('/auth/biometric/login', assertion)),
};

export const biometricsApi = {
  list: () => extractData<BiometricCredential[]>(api.get('/biometrics')),
  registrationOptions: () =>
    extractData<RegistrationOptions>(api.post('/biometrics/registration/options')),
  register: (body: { clientDataJSON: string; attestationObject: string; deviceName?: string }) =>
    extractData<BiometricCredential>(api.post('/biometrics/registration', body)),
  remove: (id: number) => api.delete(`/biometrics/${id}`).then(() => undefined),
  transferOptions: (transferId: number) =>
    extractData<AssertionOptions>(api.post(`/biometrics/transfers/${transferId}/options`)),
  confirmTransfer: (transferId: number, assertion: AssertionPayload) =>
    extractData<Transfer>(api.post(`/biometrics/transfers/${transferId}/confirm`, assertion)),
};

export const userApi = {
  me: () => extractData<User>(api.get('/users/me')),
  update: (body: { fullName: string; phone?: string; avatarUrl?: string }) =>
    extractData<User>(api.put('/users/me', body)),
  changePassword: (currentPassword: string, newPassword: string) =>
    extractData<{ message: string }>(api.post('/users/me/change-password', { currentPassword, newPassword })),
  setLanguage: (language: Language) =>
    extractData<User>(api.patch('/users/me/language', { language })),
};