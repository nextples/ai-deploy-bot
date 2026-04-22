package org.nextples.gitlabauthservice.common.util;

public final class ErrorCodes {

    public static final String BAD_REQUEST = "BAD_REQUEST";
    public static final String LINK_REQUEST_NOT_FOUND = "LINK_REQUEST_NOT_FOUND";
    public static final String LINK_REQUEST_EXPIRED = "LINK_REQUEST_EXPIRED";
    public static final String STATE_MISMATCH = "STATE_MISMATCH";
    public static final String OAUTH_CALLBACK_ERROR = "OAUTH_CALLBACK_ERROR";
    public static final String OAUTH_TOKEN_EXCHANGE_FAILED = "OAUTH_TOKEN_EXCHANGE_FAILED";
    public static final String GITLAB_USER_FETCH_FAILED = "GITLAB_USER_FETCH_FAILED";
    public static final String NOT_LINKED = "NOT_LINKED";
    public static final String REAUTH_REQUIRED = "REAUTH_REQUIRED";
    public static final String INSUFFICIENT_SCOPE = "INSUFFICIENT_SCOPE";
    public static final String TOKEN_REFRESH_FAILED = "TOKEN_REFRESH_FAILED";
    public static final String LINK_ALREADY_UNLINKED = "LINK_ALREADY_UNLINKED";
    public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";

    private ErrorCodes() {
    }
}
