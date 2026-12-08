package com.sportflow.federation.exception;

import com.sportflow.federation.generated.LicenseNotFoundFault;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.soap.SoapFault;
import org.springframework.ws.soap.SoapFaultDetail;
import org.springframework.ws.soap.server.endpoint.SoapFaultMappingExceptionResolver;

public class LicenseFaultResolver extends SoapFaultMappingExceptionResolver {

    private static final Logger log = LoggerFactory.getLogger(LicenseFaultResolver.class);

    private final Marshaller marshaller;

    public LicenseFaultResolver() {
        try {
            JAXBContext context = JAXBContext.newInstance(LicenseNotFoundFault.class);
            this.marshaller = context.createMarshaller();
        } catch (JAXBException e) {
            throw new IllegalStateException("Failed to initialize JAXB marshaller for LicenseNotFoundFault", e);
        }
    }

    @Override
    protected void customizeFault(Object endpoint, Exception ex, SoapFault fault) {
        if (ex instanceof LicenseNotFoundException notFoundEx) {
            LicenseNotFoundFault faultPayload = new LicenseNotFoundFault();
            faultPayload.setErrorCode(notFoundEx.getErrorCode());
            faultPayload.setMessage(notFoundEx.getMessage());

            SoapFaultDetail detail = fault.addFaultDetail();
            try {
                synchronized (marshaller) {
                    marshaller.marshal(faultPayload, detail.getResult());
                }
            } catch (JAXBException e) {
                log.error("Failed to marshal LicenseNotFoundFault detail: {}", e.getMessage(), e);
            }
        }
    }
}
