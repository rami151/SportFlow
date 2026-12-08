const ATHLETE_UUID_PREFIX = '00000000-0000-4000-8000-';

/**
 * Deterministically maps a numeric athlete-service ID to a valid RFC-4122-shaped UUID
 * required by competition-service registrations without modifying backend contracts.
 */
export function athleteIdToUuid(id: number): string {
  if (!Number.isInteger(id) || id < 0) {
    throw new Error(`Invalid numeric athlete id: ${id}`);
  }
  return `${ATHLETE_UUID_PREFIX}${String(id).padStart(12, '0')}`;
}

/**
 * Extracts the numeric athlete-service ID from a deterministic frontend UUID,
 * or returns null when the UUID was supplied manually outside this namespace.
 */
export function uuidToAthleteId(uuid: string): number | null {
  const normalized = uuid.trim().toLowerCase();
  if (!normalized.startsWith(ATHLETE_UUID_PREFIX)) {
    return null;
  }
  const suffix = normalized.slice(ATHLETE_UUID_PREFIX.length);
  if (!/^\d{12}$/.test(suffix)) {
    return null;
  }
  return Number.parseInt(suffix, 10);
}

export function isValidUuid(value: string): boolean {
  return /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(value.trim());
}
