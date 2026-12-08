package com.sportflow.competition.client;

import com.sportflow.competition.config.FederationSoapConfig;
import com.sportflow.competition.exception.FederationServiceUnavailableException;
import com.sportflow.competition.exception.LicenseNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.WebServiceException;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.test.client.MockWebServiceServer;
import org.springframework.xml.transform.StringSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.ws.test.client.RequestMatchers.payload;
import static org.springframework.ws.test.client.ResponseCreators.withException;
import static org.springframework.ws.test.client.ResponseCreators.withPayload;
import static org.springframework.ws.test.client.ResponseCreators.withSoapEnvelope;

class SoapFederationClientTest {

    private MockWebServiceServer mockServer;
    private SoapFederationClient soapClient;

    @BeforeEach
    void setUp() {
        FederationSoapConfig config = new FederationSoapConfig();
        Jaxb2Marshaller marshaller = config.federationMarshaller();
        try {
            marshaller.afterPropertiesSet();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        WebServiceTemplate template = config.federationWebServiceTemplate(marshaller, "http://localhost:8085/ws");
        mockServer = MockWebServiceServer.createServer(template);
        soapClient = new SoapFederationClient(template);
    }

    @Test
    @DisplayName("verifyLicense marshals VerifyLicenseRequest and parses valid SOAP response")
    void verifyLicense_Valid() {
        String expectedRequest = """
                <tns:VerifyLicenseRequest xmlns:tns="http://sportflow.com/federation">
                    <tns:licenseNumber>LIC-1001</tns:licenseNumber>
                </tns:VerifyLicenseRequest>
                """;
        String mockResponse = """
                <tns:VerifyLicenseResponse xmlns:tns="http://sportflow.com/federation">
                    <tns:valid>true</tns:valid>
                    <tns:status>VALID</tns:status>
                    <tns:athleteName>Ahmed Ben Salah</tns:athleteName>
                    <tns:expirationDate>2027-12-31</tns:expirationDate>
                </tns:VerifyLicenseResponse>
                """;

        mockServer.expect(payload(new StringSource(expectedRequest)))
                .andRespond(withPayload(new StringSource(mockResponse)));

        LicenseVerificationResult result = soapClient.verifyLicense("  LIC-1001  ");

        assertThat(result.valid()).isTrue();
        assertThat(result.status()).isEqualTo("VALID");
        assertThat(result.expiryDate()).isEqualTo(LocalDate.of(2027, 12, 31));
        mockServer.verify();
    }

    @Test
    @DisplayName("verifyLicense parses expired SOAP response cleanly")
    void verifyLicense_Expired() {
        String expectedRequest = """
                <tns:VerifyLicenseRequest xmlns:tns="http://sportflow.com/federation">
                    <tns:licenseNumber>EXPIRED-2001</tns:licenseNumber>
                </tns:VerifyLicenseRequest>
                """;
        String mockResponse = """
                <tns:VerifyLicenseResponse xmlns:tns="http://sportflow.com/federation">
                    <tns:valid>false</tns:valid>
                    <tns:status>EXPIRED</tns:status>
                    <tns:athleteName>Youssef Gharbi</tns:athleteName>
                    <tns:expirationDate>2025-06-30</tns:expirationDate>
                </tns:VerifyLicenseResponse>
                """;

        mockServer.expect(payload(new StringSource(expectedRequest)))
                .andRespond(withPayload(new StringSource(mockResponse)));

        LicenseVerificationResult result = soapClient.verifyLicense("EXPIRED-2001");

        assertThat(result.valid()).isFalse();
        assertThat(result.status()).isEqualTo("EXPIRED");
        assertThat(result.expiryDate()).isEqualTo(LocalDate.of(2025, 6, 30));
        mockServer.verify();
    }

    @Test
    @DisplayName("verifyLicense unmarshals LicenseNotFoundFault detail and throws LicenseNotFoundException")
    void verifyLicense_SoapFaultLicenseNotFound() {
        String faultEnvelope = """
                <SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
                    <SOAP-ENV:Body>
                        <SOAP-ENV:Fault>
                            <faultcode>SOAP-ENV:Client</faultcode>
                            <faultstring xml:lang="en">License not found: UNKNOWN-999</faultstring>
                            <detail>
                                <tns:LicenseNotFoundFault xmlns:tns="http://sportflow.com/federation">
                                    <tns:errorCode>LICENSE_NOT_FOUND</tns:errorCode>
                                    <tns:message>License not found: UNKNOWN-999</tns:message>
                                </tns:LicenseNotFoundFault>
                            </detail>
                        </SOAP-ENV:Fault>
                    </SOAP-ENV:Body>
                </SOAP-ENV:Envelope>
                """;

        mockServer.expect(payload(new StringSource("""
                <tns:VerifyLicenseRequest xmlns:tns="http://sportflow.com/federation">
                    <tns:licenseNumber>UNKNOWN-999</tns:licenseNumber>
                </tns:VerifyLicenseRequest>
                """)))
                .andRespond(withSoapEnvelope(new StringSource(faultEnvelope)));

        assertThatThrownBy(() -> soapClient.verifyLicense("UNKNOWN-999"))
                .isInstanceOf(LicenseNotFoundException.class)
                .hasMessageContaining("UNKNOWN-999");

        mockServer.verify();
    }

    @Test
    @DisplayName("verifyLicense rejects blank or null license without calling SOAP endpoint")
    void verifyLicense_BlankInput() {
        assertThatThrownBy(() -> soapClient.verifyLicense("   "))
                .isInstanceOf(LicenseNotFoundException.class);
        assertThatThrownBy(() -> soapClient.verifyLicense(null))
                .isInstanceOf(LicenseNotFoundException.class);
    }

    @Test
    @DisplayName("getFederalInfo returns mapped FederalInfo from SOAP response")
    void getFederalInfo_Success() {
        String expectedRequest = """
                <tns:GetFederalInfoRequest xmlns:tns="http://sportflow.com/federation">
                    <tns:federationCode>FTJ</tns:federationCode>
                </tns:GetFederalInfoRequest>
                """;
        String mockResponse = """
                <tns:GetFederalInfoResponse xmlns:tns="http://sportflow.com/federation">
                    <tns:federationName>Fédération Tunisienne de Judo</tns:federationName>
                    <tns:country>Tunisia</tns:country>
                    <tns:email>contact@ftj-sportflow.tn</tns:email>
                </tns:GetFederalInfoResponse>
                """;

        mockServer.expect(payload(new StringSource(expectedRequest)))
                .andRespond(withPayload(new StringSource(mockResponse)));

        FederalInfo info = soapClient.getFederalInfo("FTJ");

        assertThat(info.federationName()).isEqualTo("Fédération Tunisienne de Judo");
        assertThat(info.country()).isEqualTo("Tunisia");
        assertThat(info.email()).isEqualTo("contact@ftj-sportflow.tn");
        mockServer.verify();
    }

    @Test
    @DisplayName("verifyLicense throws FederationServiceUnavailableException when SOAP transport fails")
    void verifyLicense_TransportFailure() {
        mockServer.expect(payload(new StringSource("""
                <tns:VerifyLicenseRequest xmlns:tns="http://sportflow.com/federation">
                    <tns:licenseNumber>LIC-1001</tns:licenseNumber>
                </tns:VerifyLicenseRequest>
                """)))
                .andRespond(withException(new WebServiceException("Connection refused") {}));

        assertThatThrownBy(() -> soapClient.verifyLicense("LIC-1001"))
                .isInstanceOf(FederationServiceUnavailableException.class);

        mockServer.verify();
    }
}
