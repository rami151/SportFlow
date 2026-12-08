package com.sportflow.federation.service;

import com.sportflow.federation.entity.License;
import com.sportflow.federation.exception.LicenseNotFoundException;
import com.sportflow.federation.generated.GetFederalInfoResponse;
import com.sportflow.federation.generated.VerifyLicenseResponse;
import com.sportflow.federation.repository.LicenseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LicenseServiceTest {

    @Mock
    private LicenseRepository licenseRepository;

    @InjectMocks
    private LicenseService licenseService;

    @Test
    @DisplayName("Valid license returns valid=true and status=VALID")
    void verifyLicense_Valid() {
        License lic = new License("LIC-1001", "Ahmed Ben Salah", LocalDate.now().plusYears(1));
        when(licenseRepository.findByLicenseNumber("LIC-1001")).thenReturn(Optional.of(lic));

        VerifyLicenseResponse response = licenseService.verifyLicense("LIC-1001");

        assertThat(response.isValid()).isTrue();
        assertThat(response.getStatus()).isEqualTo("VALID");
        assertThat(response.getAthleteName()).isEqualTo("Ahmed Ben Salah");
        assertThat(response.getExpirationDate()).isNotNull();
    }

    @Test
    @DisplayName("Expired license returns valid=false and status=EXPIRED")
    void verifyLicense_Expired() {
        License lic = new License("EXPIRED-2001", "Youssef Gharbi", LocalDate.now().minusMonths(3));
        when(licenseRepository.findByLicenseNumber("EXPIRED-2001")).thenReturn(Optional.of(lic));

        VerifyLicenseResponse response = licenseService.verifyLicense("EXPIRED-2001");

        assertThat(response.isValid()).isFalse();
        assertThat(response.getStatus()).isEqualTo("EXPIRED");
        assertThat(response.getAthleteName()).isEqualTo("Youssef Gharbi");
    }

    @Test
    @DisplayName("Unknown license throws LicenseNotFoundException")
    void verifyLicense_NotFound() {
        when(licenseRepository.findByLicenseNumber("UNKNOWN-999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> licenseService.verifyLicense("UNKNOWN-999"))
                .isInstanceOf(LicenseNotFoundException.class)
                .hasMessageContaining("License not found");
    }

    @Test
    @DisplayName("getFederalInfo returns Tunisian federation metadata")
    void getFederalInfo() {
        GetFederalInfoResponse response = licenseService.getFederalInfo("FTJ");

        assertThat(response.getFederationName()).isEqualTo("Fédération Tunisienne de Judo");
        assertThat(response.getCountry()).isEqualTo("Tunisia");
        assertThat(response.getEmail()).contains("@");
    }
}
