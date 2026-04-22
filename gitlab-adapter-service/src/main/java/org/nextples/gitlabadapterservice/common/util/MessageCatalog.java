package org.nextples.gitlabadapterservice.common.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MessageCatalog {
    public static final String BAD_REQUEST = "Request validation failed";
    public static final String PIPELINE_CREATION_FAILED = "GitLab rejected pipeline creation";
    public static final String GITLAB_BAD_REQUEST = "GitLab rejected the request";
    public static final String GITLAB_UNAUTHORIZED = "GitLab credentials were rejected";
    public static final String GITLAB_FORBIDDEN = "GitLab access is forbidden";
    public static final String GITLAB_RESOURCE_NOT_FOUND = "Requested GitLab resource was not found";
    public static final String GITLAB_VALIDATION_ERROR = "GitLab validation failed";
    public static final String GITLAB_SERVER_ERROR = "GitLab is unavailable or returned an internal error";
    public static final String GITLAB_TIMEOUT = "GitLab request timed out";
    public static final String AUTH_USER_CONTEXT_REQUIRED = "Actor context is required for USER mode";
    public static final String AUTH_SERVICE_UNAVAILABLE = "GitLab auth service is unavailable";
    public static final String SYSTEM_TOKEN_NOT_CONFIGURED = "System GitLab token is not configured for the requested project";
    public static final String JOB_TRACE_RETRIEVAL_FAILED = "GitLab job trace retrieval failed";
    public static final String BUILD_MANIFEST_INVALID = "Build manifest artifact is not a valid JSON document";
    public static final String GITLAB_RESPONSE_UNREADABLE = "GitLab returned an unreadable error response";
    public static final String WEBHOOK_VALIDATION_FAILED = "Webhook validation failed";
    public static final String WEBHOOK_EVENT_UNSUPPORTED = "Only GitLab pipeline webhook events are supported";
    public static final String WEBHOOK_SECRET_INVALID = "GitLab webhook secret is invalid";
    public static final String WEBHOOK_EVENT_HEADER_MISSING = "X-Gitlab-Event header is required";
    public static final String WEBHOOK_EVENT_KIND_MISMATCH = "Webhook payload is not a pipeline event";
    public static final String INTERNAL_SERVER_ERROR = "Unexpected internal server error";
    public static final String PIPELINE_EVENT_ACCEPTED = "Pipeline webhook accepted";

}
