package org.nextples.telegramadapterservice.domain.exception;

public class WebhookValidationException extends RuntimeException {

    public WebhookValidationException(String message) {
        super(message);
    }
}
