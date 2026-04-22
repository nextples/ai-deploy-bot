package org.nextples.telegramadapterservice.domain.exception;

public class WebhookAuthenticationException extends RuntimeException {

    public WebhookAuthenticationException(String message) {
        super(message);
    }
}
