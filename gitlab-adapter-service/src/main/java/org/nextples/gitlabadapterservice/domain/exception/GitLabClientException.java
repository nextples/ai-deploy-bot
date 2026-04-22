package org.nextples.gitlabadapterservice.domain.exception;

import org.springframework.http.HttpStatus;

public class GitLabClientException extends RuntimeException {

    private final String errorCode;
    private final String details;
    private final HttpStatus status;

    public GitLabClientException(String errorCode, String message, String details, HttpStatus status) {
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
