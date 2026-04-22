package org.nextples.telegramadapterservice.common.util;

public final class ErrorMessageCatalog {

    public static final String MALFORMED_WEBHOOK_PAYLOAD = "Malformed Telegram webhook payload.";
    public static final String FAILED_TO_DELIVER_TELEGRAM_MESSAGE = "Failed to deliver Telegram message.";
    public static final String FAILED_TO_CALL_LLM_INTENT_PROCESSOR = "Failed to call llm-intent-processor.";
    public static final String TELEGRAM_SENDER_ID_MISSING =
            "Telegram update does not contain sender id.";
    public static final String TELEGRAM_CHAT_ID_MISSING =
            "Telegram update does not contain chat id.";
    public static final String TELEGRAM_MESSAGE_ID_MISSING =
            "Telegram update does not contain message id.";
    public static final String INVALID_TELEGRAM_WEBHOOK_SECRET =
            "Invalid Telegram webhook secret.";
    public static final String FAILED_TO_SEND_TELEGRAM_MESSAGE =
            "Failed to send Telegram message.";
    public static final String FAILED_TO_DELETE_TELEGRAM_WEBHOOK =
            "Failed to delete Telegram webhook.";

    private static final String FAILED_TO_FETCH_TELEGRAM_UPDATES_TEMPLATE =
            "Failed to fetch Telegram updates. timeoutSeconds=%d, readTimeoutMs=%d";

    private ErrorMessageCatalog() {
    }

    public static String failedToFetchTelegramUpdates(int timeoutSeconds, int readTimeoutMs) {
        return FAILED_TO_FETCH_TELEGRAM_UPDATES_TEMPLATE.formatted(timeoutSeconds, readTimeoutMs);
    }
}
