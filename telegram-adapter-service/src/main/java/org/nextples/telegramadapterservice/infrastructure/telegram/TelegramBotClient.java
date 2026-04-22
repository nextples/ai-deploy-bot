package org.nextples.telegramadapterservice.infrastructure.telegram;

import java.util.List;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;

public interface TelegramBotClient {

    void sendMessage(String chatId, String text);

    List<TelegramWebhookUpdate> getUpdates(Long offset, int limit, int timeoutSeconds);

    void deleteWebhook(boolean dropPendingUpdates);
}
