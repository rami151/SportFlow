import type { ReactNode } from 'react';

export type BadgeTone = 'ok' | 'warn' | 'err' | 'neutral' | 'live';

const STATUS_TONE_MAP: Record<string, BadgeTone> = {
  OPEN: 'ok',
  ACCEPTED: 'ok',
  VALID: 'ok',
  COMPETITION_CREATED: 'ok',
  CLOSED: 'warn',
  PENDING: 'warn',
  REGISTRATION_CREATED: 'warn',
  SCORE_UPDATE: 'warn',
  REJECTED: 'err',
  EXPIRED: 'err',
  REGISTRATION_REJECTED: 'err',
  FINISHED: 'neutral',
  END: 'neutral',
  MATCH_FINISHED: 'neutral',
  START: 'live',
  LIVE: 'live',
};

export function toneForStatus(status: string): BadgeTone {
  return STATUS_TONE_MAP[status.toUpperCase()] ?? 'neutral';
}

export function Badge({
  tone,
  children,
  mono = false,
}: {
  tone?: BadgeTone;
  children: ReactNode;
  mono?: boolean;
}) {
  const resolvedTone = tone ?? (typeof children === 'string' ? toneForStatus(children) : 'neutral');
  return <span className={`badge badge-${resolvedTone}${mono ? ' mono' : ''}`}>{children}</span>;
}
