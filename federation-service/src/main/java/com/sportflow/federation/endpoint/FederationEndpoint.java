package com.sportflow.federation.endpoint;

import com.sportflow.federation.generated.GetFederalInfoRequest;
import com.sportflow.federation.generated.GetFederalInfoResponse;
import com.sportflow.federation.generated.VerifyLicenseRequest;
import com.sportflow.federation.generated.VerifyLicenseResponse;
import com.sportflow.federation.service.LicenseService;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class FederationEndpoint {

    public static final String NAMESPACE_URI = "http://sportflow.com/federation";

    private final LicenseService licenseService;

    public FederationEndpoint(LicenseService licenseService) {
        this.licenseService = licenseService;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "VerifyLicenseRequest")
    @ResponsePayload
    public VerifyLicenseResponse verifyLicense(@RequestPayload VerifyLicenseRequest request) {
        return licenseService.verifyLicense(request.getLicenseNumber());
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetFederalInfoRequest")
    @ResponsePayload
    public GetFederalInfoResponse getFederalInfo(@RequestPayload GetFederalInfoRequest request) {
        return licenseService.getFederalInfo(request.getFederationCode());
    }
}
