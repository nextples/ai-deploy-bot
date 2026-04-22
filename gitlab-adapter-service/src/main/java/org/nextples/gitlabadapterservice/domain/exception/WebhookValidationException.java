package org.nextples.gitlabadapterservice.domain.exception;

import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.common.util.MessageCatalog;
import org.springframework.http.HttpStatus;

public class WebhookValidationException extends RuntimeException {

    private final String errorCode;
    private final String details;

    public WebhookValidationException(String details) {
        super(MessageCatalog.WEBHOOK_VALIDATION_FAILED);
        this.errorCode = ErrorCodes.WEBHOOK_VALIDATION_FAILED;
        this.details = details;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getDetails() {
        return details;
    }

    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
