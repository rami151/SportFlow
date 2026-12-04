package com.sportflow.competition.client;

import java.time.LocalDate;

public record LicenseVerificationResult(
        boolean valid,
        LocalDate expiryDate,
        String status
) {
    public static LicenseVerificationResult valid(LocalDate expiryDate) {
        return new LicenseVerificationResult(true, expiryDate, "VALID");
    }

    public static LicenseVerificationResult expired(LocalDate expiryDate) {
        return new LicenseVerificationResult(false, expiryDate, "EXPIRED");
    }
}
