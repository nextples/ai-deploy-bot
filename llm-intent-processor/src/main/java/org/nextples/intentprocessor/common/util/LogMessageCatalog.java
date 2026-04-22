package org.nextples.intentprocessor.common.util;

public final class LogMessageCatalog {

    public static final String LLM_RESPONDED = "LLM responded in {} ms";
    public static final String LLM_REQUEST_FAILED = "LLM request failed: {}";
    public static final String ALL_LLM_RETRIES_EXHAUSTED = "All LLM retry attempts exhausted: {}";
    public static final String GIGACHAT_CONFIGURED = "GigaChat configured, authenticating";
    public static final String GIGACHAT_DISABLED = "GigaChat API key not set, provider disabled";
    public static final String GIGACHAT_INIT_FAILED = "Failed to initialize GigaChatProvider";
    public static final String GIGACHAT_AUTHENTICATED = "GigaChat authenticated successfully";
    public static final String GIGACHAT_AUTH_RESPONSE_MISSING_TOKEN =
            "Authentication response missing access_token";
    public static final String GIGACHAT_AUTH_FAILED = "GigaChat authentication failed: {}";
    public static final String USING_RULE_BASED_FALLBACK = "Using rule-based fallback for text='{}'";
    public static final String NLU_PARSE_FAILED = "NLU parse failed for '{}': {}";
    public static final String DISCOVERED_SUPPORTED_INTENTS = "Discovered supported intents: {}";
    public static final String COULD_NOT_LOAD_CLASS = "Could not load class {}";
    public static final String RELEASE_FAILURE_ANALYSIS_FAILED = "Release failure analysis via LLM failed: {}";
    public static final String RELEASE_STATUS_LOOKUP_FAILED =
            "Release status lookup failed for correlationId={}";
    public static final String RELEASE_INITIATION_FAILED =
            "Release initiation failed for correlationId={}";
    public static final String GITLAB_LINK_INITIATION_FAILED =
            "GitLab link initiation failed for correlationId={}";
    public static final String GITLAB_UNLINK_FAILED =
            "GitLab unlink failed for correlationId={}";
    public static final String PROCESSING_INTENT = "Processing intent '{}' (confidence={})";
    public static final String NO_SUPPORTED_FACTORY_REGISTERED =
            "No supported factory registered for intent '{}'";
    public static final String EXECUTING_COMMAND =
            "Executing command type={} telegramUserId={} chatId={} confidence={}";
    public static final String COMMAND_COMPLETED = "Command type={} completed with status={}";
    public static final String COMMAND_FAILED = "Command type={} failed: {}";
    public static final String PREDEFINED_HELP_RESPONSE = "Using predefined help response";

    private LogMessageCatalog() {
    }
}
