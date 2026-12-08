package com.sportflow.federation.exception;

public class LicenseNotFoundException extends RuntimeException {

    private final String errorCode;

    public LicenseNotFoundException(String message) {
        this("LICENSE_NOT_FOUND", message);
    }

    public LicenseNotFoundException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
