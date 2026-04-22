package org.nextples.gitlabauthservice.domain.exception;

import org.springframework.http.HttpStatus;

public class AuthServiceException extends RuntimeException {

    private final String errorCode;
    private final String details;
    private final HttpStatus status;

    public AuthServiceException(String errorCode, String message, String details, HttpStatus status) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
        this.status = status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getDetails() {
        return details;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
