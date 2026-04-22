package org.nextples.gitlabadapterservice.domain.exception;

import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.common.util.MessageCatalog;
import org.springframework.http.HttpStatus;

public class PipelineCreationException extends RuntimeException {

    private final String errorCode;
    private final String details;
    private final HttpStatus status;

    public PipelineCreationException(String details, HttpStatus status) {
        super(MessageCatalog.PIPELINE_CREATION_FAILED);
        this.errorCode = ErrorCodes.PIPELINE_CREATION_FAILED;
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
