package org.nextples.telegramadapterservice.infrastructure.telegram.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TelegramSendMessageRequest {

    @JsonProperty("chat_id")
    String chatId;

    String text;

    @JsonProperty("parse_mode")
    String parseMode;

    @JsonProperty("disable_web_page_preview")
    Boolean disableWebPagePreview;
}
