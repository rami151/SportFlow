import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { authApi } from '../api/auth';
import { registerUnauthorizedHandler } from '../api/client';
import { clearSession, loadSession, saveSession, type StoredSession } from '../lib/authStorage';
import type { LoginRequest, RegisterRequest } from '../types/api';

interface AuthContextValue {
  session: StoredSession | null;
  sessionExpiredNotice: string | null;
  clearNotice: () => void;
  login: (payload: LoginRequest) => Promise<void>;
  register: (payload: RegisterRequest) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<StoredSession | null>(() => loadSession());
  const [sessionExpiredNotice, setSessionExpiredNotice] = useState<string | null>(null);

  useEffect(() => {
    registerUnauthorizedHandler(() => {
      setSession(null);
      setSessionExpiredNotice('Your session expired or is invalid. Please sign in again.');
    });
    return () => registerUnauthorizedHandler(null);
  }, []);

  const login = useCallback(async (payload: LoginRequest) => {
    const auth = await authApi.login(payload);
    const next: StoredSession = {
      token: auth.token,
      username: auth.username,
      email: auth.email,
      role: auth.role,
    };
    saveSession(next);
    setSessionExpiredNotice(null);
    setSession(next);
  }, []);

  const register = useCallback(async (payload: RegisterRequest) => {
    const auth = await authApi.register(payload);
    const next: StoredSession = {
      token: auth.token,
      username: auth.username,
      email: auth.email,
      role: auth.role,
    };
    saveSession(next);
    setSessionExpiredNotice(null);
    setSession(next);
  }, []);

  const logout = useCallback(() => {
    clearSession();
    setSession(null);
    setSessionExpiredNotice(null);
  }, []);

  const clearNotice = useCallback(() => setSessionExpiredNotice(null), []);

  return (
    <AuthContext.Provider value={{ session, sessionExpiredNotice, clearNotice, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
