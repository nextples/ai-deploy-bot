package org.nextples.releasemanagementservice.domain.exception;

import lombok.Getter;

@Getter
public class DomainException extends RuntimeException {

    private final String errorCode;
    private final String details;
    private final int statusCode;

    public DomainException(String errorCode, String message, String details, int statusCode) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
        this.statusCode = statusCode;
    }
}
