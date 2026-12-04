package com.sportflow.competition.client;

import com.sportflow.competition.exception.LicenseNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MockFederationClientTest {

    private MockFederationClient client;

    @BeforeEach
    void setUp() {
        client = new MockFederationClient();
    }

    @ParameterizedTest
    @ValueSource(strings = {"VALID-123", "valid-001", "  VALID_TUN_2026  "})
    @DisplayName("Licenses starting with VALID return valid=true and future expiryDate")
    void verifyLicense_Valid(String licenseNumber) {
        LicenseVerificationResult result = client.verifyLicense(licenseNumber);

        assertThat(result.valid()).isTrue();
        assertThat(result.status()).isEqualTo("VALID");
        assertThat(result.expiryDate()).isAfter(LocalDate.now());
    }

    @ParameterizedTest
    @ValueSource(strings = {"EXPIRED-123", "expired-2024", "  EXPIRED_001 "})
    @DisplayName("Licenses starting with EXPIRED return valid=false and past expiryDate")
    void verifyLicense_Expired(String licenseNumber) {
        LicenseVerificationResult result = client.verifyLicense(licenseNumber);

        assertThat(result.valid()).isFalse();
        assertThat(result.status()).isEqualTo("EXPIRED");
        assertThat(result.expiryDate()).isBefore(LocalDate.now());
    }

    @ParameterizedTest
    @ValueSource(strings = {"UNKNOWN-123", "unknown", "LIC-1001", "INVALID-1", "", "   "})
    @DisplayName("UNKNOWN, blank, or unrecognized licenses throw LicenseNotFoundException (strict Option A)")
    void verifyLicense_NotFound(String licenseNumber) {
        assertThatThrownBy(() -> client.verifyLicense(licenseNumber))
                .isInstanceOf(LicenseNotFoundException.class);
    }

    @Test
    @DisplayName("Null license throws LicenseNotFoundException")
    void verifyLicense_Null() {
        assertThatThrownBy(() -> client.verifyLicense(null))
                .isInstanceOf(LicenseNotFoundException.class);
    }

    @Test
    @DisplayName("getFederalInfo returns mock info for non-UNKNOWN license and throws for UNKNOWN")
    void getFederalInfo() {
        FederalInfo info = client.getFederalInfo("VALID-123");
        assertThat(info.federationName()).isNotBlank();
        assertThat(info.country()).isEqualTo("Tunisia");
        assertThat(info.email()).contains("@");

        assertThatThrownBy(() -> client.getFederalInfo("UNKNOWN-999"))
                .isInstanceOf(LicenseNotFoundException.class);
    }
}
