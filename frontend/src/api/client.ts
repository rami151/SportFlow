import { clearSession, loadSession } from '../lib/authStorage';
import type { ErrorResponse } from '../types/api';

const API_BASE = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/$/, '');

export class ApiError extends Error {
  readonly status: number;
  readonly details: string[];

  constructor(status: number, message: string, details: string[] = []) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.details = details;
  }
}

type UnauthorizedHandler = () => void;
let onUnauthorized: UnauthorizedHandler | null = null;

export function registerUnauthorizedHandler(handler: UnauthorizedHandler | null): void {
  onUnauthorized = handler;
}

interface RequestOptions extends Omit<RequestInit, 'body'> {
  body?: unknown;
  skipAuth?: boolean;
  responseType?: 'json' | 'text' | 'void';
}

export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { body, skipAuth = false, responseType = 'json', headers, ...init } = options;
  const session = loadSession();

  const requestHeaders = new Headers(headers);
  if (body !== undefined && !requestHeaders.has('Content-Type')) {
    requestHeaders.set('Content-Type', 'application/json');
  }
  if (!skipAuth && session?.token && !requestHeaders.has('Authorization')) {
    requestHeaders.set('Authorization', `Bearer ${session.token}`);
  }

  const normalizedPath = path.startsWith('/') ? path : `/${path}`;
  const response = await fetch(`${API_BASE}${normalizedPath}`, {
    ...init,
    headers: requestHeaders,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (!response.ok) {
    if (response.status === 401 && !skipAuth) {
      clearSession();
      onUnauthorized?.();
    }
    const parsedError = await parseErrorPayload(response);
    throw new ApiError(response.status, parsedError.message, parsedError.details ?? []);
  }

  if (responseType === 'void' || response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get('content-type') || '';
  if (responseType === 'text' || !contentType.includes('application/json')) {
    return (await response.text()) as T;
  }

  return (await response.json()) as T;
}

async function parseErrorPayload(response: Response): Promise<ErrorResponse> {
  try {
    const data = (await response.json()) as Partial<ErrorResponse>;
    return {
      status: data.status ?? response.status,
      message: data.message || `Request failed with status ${response.status}`,
      details: Array.isArray(data.details) ? data.details : [],
    };
  } catch {
    return {
      status: response.status,
      message: response.statusText || `Request failed with status ${response.status}`,
      details: [],
    };
  }
}
