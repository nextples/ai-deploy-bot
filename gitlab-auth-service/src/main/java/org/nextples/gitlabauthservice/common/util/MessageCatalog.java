package org.nextples.gitlabauthservice.common.util;

public final class MessageCatalog {

    public static final String BAD_REQUEST = "Request validation failed";
    public static final String LINK_REQUEST_NOT_FOUND = "Link request was not found";
    public static final String LINK_REQUEST_EXPIRED = "Link request has expired";
    public static final String STATE_MISMATCH = "OAuth state validation failed";
    public static final String OAUTH_CALLBACK_ERROR = "GitLab returned an OAuth callback error";
    public static final String OAUTH_TOKEN_EXCHANGE_FAILED = "Failed to exchange GitLab OAuth code";
    public static final String GITLAB_USER_FETCH_FAILED = "Failed to read GitLab user profile";
    public static final String NOT_LINKED = "Telegram account is not linked to GitLab";
    public static final String REAUTH_REQUIRED = "GitLab link requires re-authorization";
    public static final String INSUFFICIENT_SCOPE = "GitLab link does not have required scopes";
    public static final String TOKEN_REFRESH_FAILED = "Failed to refresh GitLab access token";
    public static final String LINK_ALREADY_UNLINKED = "GitLab link is already inactive";
    public static final String INTERNAL_SERVER_ERROR = "Unexpected internal server error";

    private MessageCatalog() {
    }
}
