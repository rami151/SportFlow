package com.sportflow.federation.endpoint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.ws.test.server.MockWebServiceClient;
import org.springframework.xml.transform.StringSource;

import static org.springframework.ws.test.server.RequestCreators.withPayload;
import static org.springframework.ws.test.server.ResponseMatchers.noFault;
import static org.springframework.ws.test.server.ResponseMatchers.serverOrReceiverFault;
import static org.springframework.ws.test.server.ResponseMatchers.clientOrSenderFault;
import static org.springframework.ws.test.server.ResponseMatchers.xpath;

import java.util.Map;

@SpringBootTest
class FederationEndpointIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    private MockWebServiceClient mockClient;

    private static final Map<String, String> NS = Map.of("tns", FederationEndpoint.NAMESPACE_URI);

    @BeforeEach
    void setUp() {
        mockClient = MockWebServiceClient.createClient(applicationContext);
    }

    @Test
    @DisplayName("VerifyLicense SOAP request for seeded LIC-1001 returns valid=true")
    void verifyLicenseValid() {
        StringSource request = new StringSource("""
                <tns:VerifyLicenseRequest xmlns:tns="http://sportflow.com/federation">
                    <tns:licenseNumber>LIC-1001</tns:licenseNumber>
                </tns:VerifyLicenseRequest>
                """);

        mockClient.sendRequest(withPayload(request))
                .andExpect(noFault())
                .andExpect(xpath("/tns:VerifyLicenseResponse/tns:valid", NS).evaluatesTo("true"))
                .andExpect(xpath("/tns:VerifyLicenseResponse/tns:status", NS).evaluatesTo("VALID"))
                .andExpect(xpath("/tns:VerifyLicenseResponse/tns:athleteName", NS).evaluatesTo("Ahmed Ben Salah"));
    }

    @Test
    @DisplayName("VerifyLicense SOAP request for EXPIRED-2001 returns valid=false")
    void verifyLicenseExpired() {
        StringSource request = new StringSource("""
                <tns:VerifyLicenseRequest xmlns:tns="http://sportflow.com/federation">
                    <tns:licenseNumber>EXPIRED-2001</tns:licenseNumber>
                </tns:VerifyLicenseRequest>
                """);

        mockClient.sendRequest(withPayload(request))
                .andExpect(noFault())
                .andExpect(xpath("/tns:VerifyLicenseResponse/tns:valid", NS).evaluatesTo("false"))
                .andExpect(xpath("/tns:VerifyLicenseResponse/tns:status", NS).evaluatesTo("EXPIRED"));
    }

    @Test
    @DisplayName("VerifyLicense SOAP request for unknown license returns LicenseNotFoundFault")
    void verifyLicenseNotFoundFault() {
        StringSource request = new StringSource("""
                <tns:VerifyLicenseRequest xmlns:tns="http://sportflow.com/federation">
                    <tns:licenseNumber>DOES-NOT-EXIST</tns:licenseNumber>
                </tns:VerifyLicenseRequest>
                """);

        mockClient.sendRequest(withPayload(request))
                .andExpect(clientOrSenderFault())
                .andExpect(xpath("//tns:LicenseNotFoundFault/tns:errorCode", NS).evaluatesTo("LICENSE_NOT_FOUND"));
    }

    @Test
    @DisplayName("GetFederalInfo SOAP request returns federation info")
    void getFederalInfo() {
        StringSource request = new StringSource("""
                <tns:GetFederalInfoRequest xmlns:tns="http://sportflow.com/federation">
                    <tns:federationCode>FTJ</tns:federationCode>
                </tns:GetFederalInfoRequest>
                """);

        mockClient.sendRequest(withPayload(request))
                .andExpect(noFault())
                .andExpect(xpath("/tns:GetFederalInfoResponse/tns:country", NS).evaluatesTo("Tunisia"));
    }
}
