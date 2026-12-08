package com.sportflow.competition.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.transport.http.HttpUrlConnectionMessageSender;

import java.time.Duration;

/**
 * Spring-WS SOAP client configuration active under profile "real".
 */
@Configuration
@Profile("real")
public class FederationSoapConfig {

    @Bean
    public Jaxb2Marshaller federationMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("com.sportflow.federation.wsdl");
        return marshaller;
    }

    @Bean
    public WebServiceTemplate federationWebServiceTemplate(
            Jaxb2Marshaller federationMarshaller,
            @Value("${federation.soap.url:http://localhost:8085/ws}") String soapUrl) {
        HttpUrlConnectionMessageSender messageSender = new HttpUrlConnectionMessageSender();
        messageSender.setConnectionTimeout(Duration.ofSeconds(5));
        messageSender.setReadTimeout(Duration.ofSeconds(5));

        WebServiceTemplate template = new WebServiceTemplate();
        template.setMarshaller(federationMarshaller);
        template.setUnmarshaller(federationMarshaller);
        template.setDefaultUri(soapUrl);
        template.setMessageSender(messageSender);
        return template;
    }
}
