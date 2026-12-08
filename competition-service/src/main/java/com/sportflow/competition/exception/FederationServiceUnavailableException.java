package com.sportflow.competition.exception;

/**
 * Thrown when the remote Federation SOAP service is unreachable or returns an unexpected transport/server error.
 */
public class FederationServiceUnavailableException extends RuntimeException {

    public FederationServiceUnavailableException(String message) {
        super(message);
    }

    public FederationServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
