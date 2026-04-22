package org.nextples.gitlabadapterservice.domain.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends RuntimeException {

    private final String errorCode;
    private final String details;

    public ResourceNotFoundException(String errorCode, String message, String details) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getDetails() {
        return details;
    }

    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
