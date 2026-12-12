import type { User } from './user';

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface OtpDispatchResponse {
  message: string;
  devOtp?: string;
  expiresAt: string;
}