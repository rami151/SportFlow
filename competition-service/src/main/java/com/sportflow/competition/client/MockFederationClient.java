package com.sportflow.competition.client;

import com.sportflow.competition.exception.LicenseNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Mock implementation of FederationClient active under profile "mock" (default in Phase 2).
 * Option A (strict):
 *  - Starts with "VALID" -> valid
 *  - Starts with "EXPIRED" -> expired
 *  - Starts with "UNKNOWN" or any other prefix -> throws LicenseNotFoundException
 */
@Component
@Profile("mock")
public class MockFederationClient implements FederationClient {

    private static final Logger log = LoggerFactory.getLogger(MockFederationClient.class);

    @Override
    public LicenseVerificationResult verifyLicense(String licenseNumber) {
        log.info("[MOCK] Verifying license with Federation mock: {}", licenseNumber);
        if (licenseNumber == null || licenseNumber.isBlank()) {
            throw new LicenseNotFoundException("License number must not be blank");
        }

        String normalized = licenseNumber.trim().toUpperCase();
        if (normalized.startsWith("VALID")) {
            return LicenseVerificationResult.valid(LocalDate.now().plusYears(1));
        }
        if (normalized.startsWith("EXPIRED")) {
            return LicenseVerificationResult.expired(LocalDate.now().minusMonths(1));
        }
        throw new LicenseNotFoundException("License not found in mock federation registry: " + licenseNumber);
    }

    @Override
    public FederalInfo getFederalInfo(String licenseNumber) {
        log.info("[MOCK] Fetching federal info for license: {}", licenseNumber);
        if (licenseNumber == null || licenseNumber.isBlank()
                || licenseNumber.trim().toUpperCase().startsWith("UNKNOWN")) {
            throw new LicenseNotFoundException("Federation record not found for license: " + licenseNumber);
        }
        return new FederalInfo(
                "Tunisian Sports Federation",
                "Tunisia",
                "contact@federation.sportflow.tn"
        );
    }
}
