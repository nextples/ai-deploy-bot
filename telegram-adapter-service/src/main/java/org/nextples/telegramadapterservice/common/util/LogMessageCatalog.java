package org.nextples.telegramadapterservice.common.util;

public final class LogMessageCatalog {

    public static final String IGNORING_UNSUPPORTED_UPDATE = "Ignoring unsupported Telegram update";
    public static final String INTENT_PROCESSOR_CALL_FAILED =
            "llm-intent-processor call failed for correlationId={}";
    public static final String POLLING_STARTUP_SKIPPED =
            "Telegram polling is enabled, but bot token is empty. Polling startup hook is skipped.";
    public static final String POLLING_MODE_ENABLED =
            "Telegram polling mode enabled; webhook removed, dropPendingUpdatesOnStartup={}";
    public static final String POLLING_ITERATION_SKIPPED =
            "Telegram polling is enabled, but bot token is empty. Polling iteration skipped.";
    public static final String POLLING_ITERATION_FAILED = "Telegram polling iteration failed: {}";
    public static final String POLLING_FETCH_FAILED = "Telegram polling fetch failed";
    public static final String POLLED_UPDATE_HANDLING_FAILED =
            "Failed to handle polled Telegram updateId={}";

    private LogMessageCatalog() {
    }
}
