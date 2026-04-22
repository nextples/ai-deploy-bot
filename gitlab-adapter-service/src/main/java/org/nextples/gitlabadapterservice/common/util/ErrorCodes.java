package org.nextples.gitlabadapterservice.common.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorCodes {

    public static final String BAD_REQUEST = "BAD_REQUEST";
    public static final String BAD_REQUEST_TO_GITLAB = "BAD_REQUEST_TO_GITLAB";
    public static final String GITLAB_UNAUTHORIZED = "GITLAB_UNAUTHORIZED";
    public static final String GITLAB_FORBIDDEN = "GITLAB_FORBIDDEN";
    public static final String GITLAB_RESOURCE_NOT_FOUND = "GITLAB_RESOURCE_NOT_FOUND";
    public static final String GITLAB_VALIDATION_ERROR = "GITLAB_VALIDATION_ERROR";
    public static final String GITLAB_SERVER_ERROR = "GITLAB_SERVER_ERROR";
    public static final String GITLAB_TIMEOUT = "GITLAB_TIMEOUT";
    public static final String AUTH_USER_CONTEXT_REQUIRED = "AUTH_USER_CONTEXT_REQUIRED";
    public static final String AUTH_SERVICE_UNAVAILABLE = "AUTH_SERVICE_UNAVAILABLE";
    public static final String SYSTEM_TOKEN_NOT_CONFIGURED = "SYSTEM_TOKEN_NOT_CONFIGURED";
    public static final String JOB_TRACE_RETRIEVAL_FAILED = "JOB_TRACE_RETRIEVAL_FAILED";
    public static final String PIPELINE_CREATION_FAILED = "PIPELINE_CREATION_FAILED";
    public static final String WEBHOOK_VALIDATION_FAILED = "WEBHOOK_VALIDATION_FAILED";

}
