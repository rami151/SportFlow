import type { AgeCategory, WeightCategory } from '../types/api';

export interface EligibilityPreview {
  eligible: boolean;
  reasons: string[];
  computedAgeCategory: AgeCategory | null;
  computedWeightCategory: WeightCategory | null;
}

export const ELIGIBILITY_BOUNDS = {
  minAge: 6,
  maxAge: 80,
  minWeight: 20.0,
  maxWeight: 200.0,
  juniorMaxAge: 17,
  seniorMinAge: 18,
  seniorMaxAge: 35,
  veteranMinAge: 36,
} as const;

export function inferAgeCategory(age: number): AgeCategory | null {
  if (!Number.isFinite(age) || age < ELIGIBILITY_BOUNDS.minAge || age > ELIGIBILITY_BOUNDS.maxAge) {
    return null;
  }
  if (age <= ELIGIBILITY_BOUNDS.juniorMaxAge) return 'JUNIOR';
  if (age <= ELIGIBILITY_BOUNDS.seniorMaxAge) return 'SENIOR';
  return 'VETERAN';
}

export function inferWeightCategory(weight: number): WeightCategory | null {
  if (!Number.isFinite(weight) || weight < ELIGIBILITY_BOUNDS.minWeight || weight > ELIGIBILITY_BOUNDS.maxWeight) {
    return null;
  }
  if (weight < 65.0) return 'LIGHTWEIGHT';
  if (weight <= 85.0) return 'MIDDLEWEIGHT';
  return 'HEAVYWEIGHT';
}

/**
 * Mirrors EligibilityProperties & EligibilityGrpcServiceImpl rules so coaches/organizers
 * see likely rejection reasons before sending the registration request.
 */
export function previewEligibility(
  age: number,
  weight: number,
  licenseNumber: string,
  category: string,
): EligibilityPreview {
  const reasons: string[] = [];
  if (!licenseNumber.trim()) {
    reasons.push('LICENSE_INVALID');
  }
  if (!Number.isFinite(age) || age < ELIGIBILITY_BOUNDS.minAge || age > ELIGIBILITY_BOUNDS.maxAge) {
    reasons.push('AGE_OUT_OF_RANGE');
  }
  if (!Number.isFinite(weight) || weight < ELIGIBILITY_BOUNDS.minWeight || weight > ELIGIBILITY_BOUNDS.maxWeight) {
    reasons.push('WEIGHT_OUT_OF_RANGE');
  }

  const ageCat = inferAgeCategory(age);
  const weightCat = inferWeightCategory(weight);
  const normalizedCat = category.trim().toUpperCase();

  if (normalizedCat && ageCat) {
    const [reqAgeCat, reqWeightCat] = normalizedCat.split('_');
    const validAgeBase = reqAgeCat === 'JUNIOR' || reqAgeCat === 'SENIOR' || reqAgeCat === 'VETERAN';
    const validWeightSuffix =
      !reqWeightCat || reqWeightCat === 'LIGHTWEIGHT' || reqWeightCat === 'MIDDLEWEIGHT' || reqWeightCat === 'HEAVYWEIGHT';
    if (!validAgeBase || !validWeightSuffix || reqAgeCat !== ageCat) {
      reasons.push('CATEGORY_MISMATCH');
    }
  } else if (!normalizedCat) {
    reasons.push('CATEGORY_MISMATCH');
  }

  return {
    eligible: reasons.length === 0,
    reasons,
    computedAgeCategory: ageCat,
    computedWeightCategory: weightCat,
  };
}

export const SAMPLE_LICENSES = [
  { number: 'LIC-1001', note: 'Valid (Ahmed Ben Salah, exp 2027-12-31)' },
  { number: 'LIC-1002', note: 'Valid (Sarra Trabelsi, exp 2027-08-31)' },
  { number: 'EXPIRED-2001', note: 'Expired (exp 2025-06-30)' },
] as const;
