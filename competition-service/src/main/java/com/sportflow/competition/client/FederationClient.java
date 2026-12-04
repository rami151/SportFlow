package com.sportflow.competition.client;

public interface FederationClient {
    LicenseVerificationResult verifyLicense(String licenseNumber);
    FederalInfo getFederalInfo(String licenseNumber);
}
