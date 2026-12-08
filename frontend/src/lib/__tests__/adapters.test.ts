import { describe, expect, it } from 'vitest';
import { athleteIdToUuid, isValidUuid, uuidToAthleteId } from '../athleteUuid';
import { inferAgeCategory, inferWeightCategory, previewEligibility } from '../eligibility';
import { formatShortId } from '../format';

describe('formatShortId', () => {
  it('preserves leading and trailing segments for long UUIDs so deterministic IDs remain distinct', () => {
    expect(formatShortId('00000000-0000-4000-8000-000000000001')).toBe('0000…0001');
    expect(formatShortId('00000000-0000-4000-8000-000000000003')).toBe('0000…0003');
    expect(formatShortId(42)).toBe('42');
  });
});

describe('athleteUuid', () => {
  it('round-trips deterministic numeric athlete IDs to RFC-4122 UUIDs', () => {
    const uuid = athleteIdToUuid(42);
    expect(isValidUuid(uuid)).toBe(true);
    expect(uuid).toBe('00000000-0000-4000-8000-000000000042');
    expect(uuidToAthleteId(uuid)).toBe(42);
  });

  it('returns null for arbitrary external UUIDs', () => {
    expect(uuidToAthleteId('11111111-1111-1111-1111-111111111111')).toBeNull();
  });
});

describe('eligibility preview', () => {
  it('computes age and weight categories matching backend rules', () => {
    expect(inferAgeCategory(16)).toBe('JUNIOR');
    expect(inferAgeCategory(24)).toBe('SENIOR');
    expect(inferAgeCategory(40)).toBe('VETERAN');
    expect(inferAgeCategory(85)).toBeNull();

    expect(inferWeightCategory(60)).toBe('LIGHTWEIGHT');
    expect(inferWeightCategory(73)).toBe('MIDDLEWEIGHT');
    expect(inferWeightCategory(95)).toBe('HEAVYWEIGHT');
    expect(inferWeightCategory(15)).toBeNull();
  });

  it('detects category mismatch and out-of-range inputs', () => {
    const mismatch = previewEligibility(16, 60.0, 'LIC-1001', 'SENIOR');
    expect(mismatch.eligible).toBe(false);
    expect(mismatch.reasons).toContain('CATEGORY_MISMATCH');

    const ok = previewEligibility(24, 73.0, 'LIC-1001', 'SENIOR_MIDDLEWEIGHT');
    expect(ok.eligible).toBe(true);
    expect(ok.reasons).toEqual([]);
  });
});
