package com.sportflow.competition.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Phase 3 placeholder for the real SOAP client calling Dhia's Federation Service.
 * Active only when Spring profile "real" is enabled (SPRING_PROFILES_ACTIVE=real).
 *
 * TODO (Phase 3 - Real SOAP Integration):
 *  1. Add `spring-boot-starter-web-services` and a WSDL/XSD code-gen Maven plugin
 *     (`org.codehaus.mojo:jaxb2-maven-plugin` or `org.apache.cxf:cxf-codegen-plugin` / `com.helger.maven:jaxws-maven-plugin`)
 *     in `competition-service/pom.xml` pointing to `../contracts/wsdl/federation.wsdl` (and `federation.xsd`).
 *  2. Configure a `Jaxb2Marshaller` bean with contextPath matching generated package (`com.sportflow.federation.wsdl`)
 *     and a `WebServiceTemplate` bean pointing to `${FEDERATION_SOAP_URL:http://localhost:8085/ws}`.
 *  3. Implement `verifyLicense(licenseNumber)`:
 *     - Build `VerifyLicenseRequest` (`setLicenseNumber(licenseNumber)`).
 *     - Call `webServiceTemplate.marshalSendAndReceive(soapUrl, request, new SoapActionCallback("http://sportflow.com/federation/VerifyLicense"))`.
 *     - Map `VerifyLicenseResponse` (`isValid()`, `getExpirationDate()`, `getStatus()`) to `LicenseVerificationResult`.
 *     - Catch `SoapFaultClientException` (e.g., `LicenseNotFoundFault`) and map it to `LicenseNotFoundException`.
 *  4. Implement `getFederalInfo(licenseNumber)`:
 *     - Build `GetFederalInfoRequest`, send via `WebServiceTemplate` with SOAPAction `"http://sportflow.com/federation/GetFederalInfo"`,
 *       and map `GetFederalInfoResponse` (`federationName`, `country`, `email`) to `FederalInfo`.
 */
@Component
@Profile("real")
public class SoapFederationClient implements FederationClient {

    private static final Logger log = LoggerFactory.getLogger(SoapFederationClient.class);

    private final String soapUrl;

    public SoapFederationClient(@Value("${federation.soap.url:http://localhost:8085/ws}") String soapUrl) {
        this.soapUrl = soapUrl;
    }

    @Override
    public LicenseVerificationResult verifyLicense(String licenseNumber) {
        log.warn("[REAL SOAP PLACEHOLDER] Cannot verify license '{}' against {} - not implemented until Phase 3",
                licenseNumber, soapUrl);
        throw new UnsupportedOperationException(
                "SoapFederationClient is a Phase 3 placeholder. Use profile 'mock' for Phase 2."
        );
    }

    @Override
    public FederalInfo getFederalInfo(String licenseNumber) {
        log.warn("[REAL SOAP PLACEHOLDER] Cannot fetch federal info for '{}' against {} - not implemented until Phase 3",
                licenseNumber, soapUrl);
        throw new UnsupportedOperationException(
                "SoapFederationClient is a Phase 3 placeholder. Use profile 'mock' for Phase 2."
        );
    }
}
