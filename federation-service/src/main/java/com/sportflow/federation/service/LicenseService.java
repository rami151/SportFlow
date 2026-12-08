package com.sportflow.federation.service;

import com.sportflow.federation.entity.License;
import com.sportflow.federation.exception.LicenseNotFoundException;
import com.sportflow.federation.generated.GetFederalInfoResponse;
import com.sportflow.federation.generated.VerifyLicenseResponse;
import com.sportflow.federation.repository.LicenseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class LicenseService {

    private static final Logger log = LoggerFactory.getLogger(LicenseService.class);

    private final LicenseRepository licenseRepository;

    public LicenseService(LicenseRepository licenseRepository) {
        this.licenseRepository = licenseRepository;
    }

    public VerifyLicenseResponse verifyLicense(String licenseNumber) {
        log.info("Verifying license via SOAP service: {}", licenseNumber);
        if (licenseNumber == null || licenseNumber.isBlank()) {
            throw new LicenseNotFoundException("LICENSE_NOT_FOUND", "License number must not be blank");
        }

        License license = licenseRepository.findByLicenseNumber(licenseNumber.trim())
                .orElseThrow(() -> new LicenseNotFoundException(
                        "LICENSE_NOT_FOUND",
                        "License not found: " + licenseNumber
                ));

        boolean valid = license.isValid();
        VerifyLicenseResponse response = new VerifyLicenseResponse();
        response.setValid(valid);
        response.setStatus(valid ? "VALID" : "EXPIRED");
        response.setAthleteName(license.getAthleteName());
        response.setExpirationDate(toXmlGregorianCalendar(license.getExpirationDate()));
        return response;
    }

    public GetFederalInfoResponse getFederalInfo(String federationCode) {
        log.info("Fetching federal info for federationCode: {}", federationCode);
        GetFederalInfoResponse response = new GetFederalInfoResponse();
        if ("FTJ".equalsIgnoreCase(federationCode) || federationCode == null || federationCode.isBlank()) {
            response.setFederationName("Fédération Tunisienne de Judo");
            response.setCountry("Tunisia");
            response.setEmail("contact@ftj-sportflow.tn");
        } else {
            response.setFederationName("SportFlow National Federation (" + federationCode.trim().toUpperCase() + ")");
            response.setCountry("Tunisia");
            response.setEmail("contact@" + federationCode.trim().toLowerCase() + "-sportflow.tn");
        }
        return response;
    }

    private XMLGregorianCalendar toXmlGregorianCalendar(LocalDate date) {
        if (date == null) {
            return null;
        }
        try {
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(date.toString());
        } catch (DatatypeConfigurationException e) {
            throw new IllegalStateException("Failed to convert LocalDate to XMLGregorianCalendar", e);
        }
    }
}
