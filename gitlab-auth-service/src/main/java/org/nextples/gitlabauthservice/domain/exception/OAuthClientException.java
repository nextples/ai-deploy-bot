package org.nextples.gitlabauthservice.domain.exception;

public class OAuthClientException extends RuntimeException {

    public OAuthClientException(String message, Throwable cause) {
        super(message, cause);
    }

    public OAuthClientException(String message) {
        super(message);
    }
}
