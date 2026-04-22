package org.nextples.telegramadapterservice.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class NormalizedTelegramMessage {

    String telegramUserId;
    String chatId;
    String messageId;
    String text;
    String correlationId;
    Instant timestamp;
    String sourceChannel;
    String chatType;
    String replyToMessageId;
    Long updateId;
}
