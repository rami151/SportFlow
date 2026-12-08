import { apiRequest } from './client';
import type { AuthResponse, LoginRequest, RegisterRequest, TokenValidationResponse } from '../types/api';

export const authApi = {
  login: (payload: LoginRequest) =>
    apiRequest<AuthResponse>('/auth/login', { method: 'POST', body: payload, skipAuth: true }),

  register: (payload: RegisterRequest) =>
    apiRequest<AuthResponse>('/auth/register', { method: 'POST', body: payload, skipAuth: true }),

  validate: (token: string) =>
    apiRequest<TokenValidationResponse>('/auth/validate', {
      method: 'GET',
      skipAuth: true,
      headers: { Authorization: `Bearer ${token}` },
    }),
};
