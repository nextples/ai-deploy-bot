package org.nextples.telegramadapterservice.infrastructure.telegram;

import java.util.List;
import java.util.Map;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;
import org.nextples.telegramadapterservice.common.util.ErrorMessageCatalog;
import org.nextples.telegramadapterservice.config.TelegramBotProperties;
import org.nextples.telegramadapterservice.domain.exception.TelegramDeliveryException;
import org.nextples.telegramadapterservice.infrastructure.telegram.dto.TelegramDeleteWebhookRequest;
import org.nextples.telegramadapterservice.infrastructure.telegram.dto.TelegramGetUpdatesResponse;
import org.nextples.telegramadapterservice.infrastructure.telegram.dto.TelegramSendMessageRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class HttpTelegramBotClient implements TelegramBotClient {

    private final RestClient telegramRestClient;
    private final RestClient telegramPollingRestClient;
    private final TelegramBotProperties properties;

    public HttpTelegramBotClient(
            RestClient telegramRestClient,
            @Qualifier("telegramPollingRestClient") RestClient telegramPollingRestClient,
            TelegramBotProperties properties
    ) {
        this.telegramRestClient = telegramRestClient;
        this.telegramPollingRestClient = telegramPollingRestClient;
        this.properties = properties;
    }

    @Override
    public void sendMessage(String chatId, String text) {
        TelegramSendMessageRequest request = TelegramSendMessageRequest.builder()
                .chatId(chatId)
                .text(text)
                .parseMode("HTML")
                .disableWebPagePreview(Boolean.TRUE)
                .build();

        try {
            telegramRestClient.post()
                    .uri(properties.getSendMessagePath(), Map.of("token", properties.getToken()))
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new TelegramDeliveryException(ErrorMessageCatalog.FAILED_TO_SEND_TELEGRAM_MESSAGE, exception);
        }
    }

    @Override
    public List<TelegramWebhookUpdate> getUpdates(Long offset, int limit, int timeoutSeconds) {
        try {
            TelegramGetUpdatesResponse response = telegramPollingRestClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path(properties.getGetUpdatesPath());
                        if (offset != null) {
                            uriBuilder.queryParam("offset", offset);
                        }
                        uriBuilder.queryParam("limit", limit);
                        uriBuilder.queryParam("timeout", timeoutSeconds);
                        return uriBuilder.build(Map.of("token", properties.getToken()));
                    })
                    .retrieve()
                    .body(TelegramGetUpdatesResponse.class);
            if (response == null || response.getResult() == null) {
                return List.of();
            }
            return response.getResult();
        } catch (RestClientException exception) {
            throw new TelegramDeliveryException(
                    ErrorMessageCatalog.failedToFetchTelegramUpdates(
                            timeoutSeconds,
                            properties.getReadTimeoutMs()
                    ),
                    exception
            );
        }
    }

    @Override
    public void deleteWebhook(boolean dropPendingUpdates) {
        TelegramDeleteWebhookRequest request = new TelegramDeleteWebhookRequest(dropPendingUpdates);

        try {
            telegramRestClient.post()
                    .uri(properties.getDeleteWebhookPath(), Map.of("token", properties.getToken()))
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new TelegramDeliveryException(ErrorMessageCatalog.FAILED_TO_DELETE_TELEGRAM_WEBHOOK, exception);
        }
    }
}
