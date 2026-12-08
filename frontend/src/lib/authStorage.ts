import type { Role } from '../types/api';

export interface StoredSession {
  token: string;
  username: string;
  email: string;
  role: Role;
}

const SESSION_KEY = 'sportflow.session';

export function loadSession(): StoredSession | null {
  try {
    const raw = localStorage.getItem(SESSION_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as StoredSession;
    if (!parsed?.token || !parsed?.username || !parsed?.role) return null;
    return parsed;
  } catch {
    return null;
  }
}

export function saveSession(session: StoredSession): void {
  localStorage.setItem(SESSION_KEY, JSON.stringify(session));
}

export function clearSession(): void {
  localStorage.removeItem(SESSION_KEY);
}

export function canManageCompetitions(role: Role | undefined): boolean {
  return role === 'ADMIN' || role === 'ORGANIZER';
}

export function canManageClubs(role: Role | undefined): boolean {
  return role === 'ADMIN' || role === 'COACH';
}

export function canManageAthletes(role: Role | undefined): boolean {
  return role === 'ADMIN' || role === 'COACH';
}

export function canOperateLiveMatches(role: Role | undefined): boolean {
  return role === 'ADMIN' || role === 'ORGANIZER';
}
