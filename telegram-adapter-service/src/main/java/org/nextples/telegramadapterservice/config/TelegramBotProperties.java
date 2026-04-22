package org.nextples.telegramadapterservice.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@ConfigurationProperties(prefix = "telegram.bot")
public class TelegramBotProperties {

    private String apiBaseUrl = "https://api.telegram.org";
    private String token;
    private String webhookSecret;
    private String sendMessagePath = "/bot{token}/sendMessage";
    private String getUpdatesPath = "/bot{token}/getUpdates";
    private String deleteWebhookPath = "/bot{token}/deleteWebhook";
    private int connectTimeoutMs = 3000;
    private int readTimeoutMs = 10000;

    @Valid
    private Polling polling = new Polling();

    @Data
    public static class Polling {

        private boolean enabled;

        @Min(1)
        private long fixedDelayMs = 5000;

        @Min(0)
        private long initialDelayMs = 2000;

        @Min(0)
        private int timeoutSeconds = 10;

        @Min(1)
        private int maxUpdatesPerRequest = 20;

        private boolean dropPendingUpdatesOnStartup = true;
    }
}
