export function formatUtcDate(iso: string | null | undefined): string {
  if (!iso) return '—';
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return iso;
  return date.toISOString().replace('T', ' ').slice(0, 16) + ' UTC';
}

export function formatShortId(id: string | number): string {
  const s = String(id);
  if (s.length <= 12) return s;
  return `${s.slice(0, 4)}…${s.slice(-4)}`;
}

export function toDatetimeLocalValue(iso: string | undefined): string {
  if (!iso) {
    const d = new Date(Date.now() + 7 * 86_400_000);
    return d.toISOString().slice(0, 16);
  }
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return '';
  return d.toISOString().slice(0, 16);
}

export function datetimeLocalToUtcIso(value: string): string {
  if (!value) return new Date().toISOString();
  const normalized = value.endsWith('Z') ? value : `${value}:00Z`;
  const d = new Date(normalized);
  return Number.isNaN(d.getTime()) ? new Date(value).toISOString() : d.toISOString();
}
