package org.nextples.intentprocessor.common.util;

public final class ErrorMessageCatalog {

    public static final String LLM_REQUEST_REQUIRES_PROMPT_OR_MESSAGE = "systemPrompt or userMessage is required";
    public static final String FAILED_TO_CREATE_SSL_CONTEXT = "Failed to create SSL context";
    public static final String GIGACHAT_AUTHENTICATION_FAILED = "Authentication failed";
    public static final String GIGACHAT_EMPTY_RESPONSE = "Empty response from GigaChat";
    public static final String GITLAB_AUTH_SERVICE_RETURNED_ERROR = "gitlab-auth-service returned an error";
    public static final String FAILED_TO_CALL_GITLAB_AUTH_SERVICE = "Failed to call gitlab-auth-service";
    public static final String FAILED_TO_CALL_RELEASE_MANAGEMENT_SERVICE = "Failed to call release-management-service";
    public static final String RELEASE_MANAGEMENT_SERVICE_RETURNED_ERROR =
            "release-management-service returned an error";

    private static final String LLM_UNAVAILABLE_AFTER_RETRIES_TEMPLATE =
            "LLM недоступен после всех попыток: %s";
    private static final String FAILED_TO_PARSE_LLM_RESPONSE_TEMPLATE =
            "Failed to parse LLM response: %s";

    private ErrorMessageCatalog() {
    }

    public static String llmUnavailableAfterRetries(String reason) {
        return LLM_UNAVAILABLE_AFTER_RETRIES_TEMPLATE.formatted(reason);
    }

    public static String failedToParseLlmResponse(String reason) {
        return FAILED_TO_PARSE_LLM_RESPONSE_TEMPLATE.formatted(reason);
    }
}
