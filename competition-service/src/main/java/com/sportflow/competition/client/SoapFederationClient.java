package com.sportflow.competition.client;

import com.sportflow.competition.exception.FederationServiceUnavailableException;
import com.sportflow.competition.exception.LicenseNotFoundException;
import com.sportflow.federation.wsdl.GetFederalInfoRequest;
import com.sportflow.federation.wsdl.GetFederalInfoResponse;
import com.sportflow.federation.wsdl.LicenseNotFoundFault;
import com.sportflow.federation.wsdl.VerifyLicenseRequest;
import com.sportflow.federation.wsdl.VerifyLicenseResponse;
import jakarta.xml.bind.JAXBElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.ws.WebServiceException;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.SoapFaultDetail;
import org.springframework.ws.soap.SoapFaultDetailElement;
import org.springframework.ws.soap.client.SoapFaultClientException;
import org.springframework.ws.soap.client.core.SoapActionCallback;

import javax.xml.datatype.XMLGregorianCalendar;
import java.time.LocalDate;
import java.util.Iterator;

/**
 * SOAP client calling Dhia's federation-service when Spring profile "real" is active.
 */
@Component
@Profile("real")
public class SoapFederationClient implements FederationClient {

    private static final Logger log = LoggerFactory.getLogger(SoapFederationClient.class);

    static final String VERIFY_LICENSE_SOAP_ACTION = "http://sportflow.com/federation/VerifyLicense";
    static final String GET_FEDERAL_INFO_SOAP_ACTION = "http://sportflow.com/federation/GetFederalInfo";

    private final WebServiceTemplate webServiceTemplate;

    public SoapFederationClient(WebServiceTemplate webServiceTemplate) {
        this.webServiceTemplate = webServiceTemplate;
    }

    @Override
    public LicenseVerificationResult verifyLicense(String licenseNumber) {
        if (licenseNumber == null || licenseNumber.isBlank()) {
            throw new LicenseNotFoundException("License number must not be blank");
        }

        VerifyLicenseRequest request = new VerifyLicenseRequest();
        request.setLicenseNumber(licenseNumber.trim());

        log.info("[SOAP] Calling Federation VerifyLicense for license '{}'", request.getLicenseNumber());
        try {
            Object raw = webServiceTemplate.marshalSendAndReceive(
                    request,
                    new SoapActionCallback(VERIFY_LICENSE_SOAP_ACTION)
            );
            VerifyLicenseResponse response = unwrap(raw, VerifyLicenseResponse.class);
            LocalDate expiryDate = toLocalDate(response.getExpirationDate());
            return new LicenseVerificationResult(response.isValid(), expiryDate, response.getStatus());
        } catch (SoapFaultClientException faultEx) {
            throw translateSoapFault(faultEx, licenseNumber);
        } catch (WebServiceException ex) {
            log.error("[SOAP] Failed contacting Federation service at {}: {}",
                    webServiceTemplate.getDefaultUri(), ex.getMessage());
            throw new FederationServiceUnavailableException("Federation SOAP service unavailable", ex);
        }
    }

    @Override
    public FederalInfo getFederalInfo(String licenseNumber) {
        if (licenseNumber == null || licenseNumber.isBlank()) {
            throw new LicenseNotFoundException("License or federation code must not be blank");
        }

        GetFederalInfoRequest request = new GetFederalInfoRequest();
        request.setFederationCode(licenseNumber.trim());

        log.info("[SOAP] Calling Federation GetFederalInfo for '{}'", request.getFederationCode());
        try {
            Object raw = webServiceTemplate.marshalSendAndReceive(
                    request,
                    new SoapActionCallback(GET_FEDERAL_INFO_SOAP_ACTION)
            );
            GetFederalInfoResponse response = unwrap(raw, GetFederalInfoResponse.class);
            return new FederalInfo(
                    response.getFederationName(),
                    response.getCountry(),
                    response.getEmail()
            );
        } catch (SoapFaultClientException faultEx) {
            throw translateSoapFault(faultEx, licenseNumber);
        } catch (WebServiceException ex) {
            log.error("[SOAP] Failed contacting Federation service at {}: {}",
                    webServiceTemplate.getDefaultUri(), ex.getMessage());
            throw new FederationServiceUnavailableException("Federation SOAP service unavailable", ex);
        }
    }

    private RuntimeException translateSoapFault(SoapFaultClientException faultEx, String licenseNumber) {
        LicenseNotFoundFault notFoundFault = extractLicenseNotFoundFault(faultEx);
        if (notFoundFault != null) {
            String message = notFoundFault.getMessage() != null
                    ? notFoundFault.getMessage()
                    : "License not found: " + licenseNumber;
            return new LicenseNotFoundException(message, faultEx);
        }

        String reason = faultEx.getFaultStringOrReason();
        if (reason != null && reason.toLowerCase().contains("not found")) {
            return new LicenseNotFoundException(reason, faultEx);
        }

        return new FederationServiceUnavailableException(
                "Federation SOAP fault: " + (reason != null ? reason : faultEx.getMessage()),
                faultEx
        );
    }

    private LicenseNotFoundFault extractLicenseNotFoundFault(SoapFaultClientException faultEx) {
        if (faultEx.getSoapFault() == null || webServiceTemplate.getUnmarshaller() == null) {
            return null;
        }
        SoapFaultDetail detail = faultEx.getSoapFault().getFaultDetail();
        if (detail == null) {
            return null;
        }
        Iterator<SoapFaultDetailElement> entries = detail.getDetailEntries();
        while (entries.hasNext()) {
            SoapFaultDetailElement entry = entries.next();
            try {
                Object unmarshalled = webServiceTemplate.getUnmarshaller().unmarshal(entry.getSource());
                if (unmarshalled instanceof JAXBElement<?> jaxbElement
                        && jaxbElement.getValue() instanceof LicenseNotFoundFault fault) {
                    return fault;
                }
                if (unmarshalled instanceof LicenseNotFoundFault fault) {
                    return fault;
                }
            } catch (Exception ex) {
                log.debug("Could not unmarshal SOAP fault detail entry as LicenseNotFoundFault: {}", ex.getMessage());
            }
        }
        return null;
    }

    private static <T> T unwrap(Object raw, Class<T> targetType) {
        Object value = (raw instanceof JAXBElement<?> jaxbElement) ? jaxbElement.getValue() : raw;
        if (targetType.isInstance(value)) {
            return targetType.cast(value);
        }
        throw new FederationServiceUnavailableException(
                "Unexpected SOAP response type: " + (value != null ? value.getClass().getName() : "null")
        );
    }

    private static LocalDate toLocalDate(XMLGregorianCalendar calendar) {
        if (calendar == null) {
            return null;
        }
        return LocalDate.of(calendar.getYear(), calendar.getMonth(), calendar.getDay());
    }
}
