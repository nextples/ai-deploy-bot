package org.nextples.telegramadapterservice.infrastructure.telegram.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.Data;
import org.nextples.telegramadapterservice.api.dto.request.TelegramWebhookUpdate;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TelegramGetUpdatesResponse {

    private List<TelegramWebhookUpdate> result;
}
