package org.nextples.telegramadapterservice.infrastructure.intent.dto;

import java.time.Instant;
import lombok.Data;

@Data
public class IntentProcessorRequest {

    private String telegramUserId;
    private String chatId;
    private String messageId;
    private String text;
    private String correlationId;
    private Instant timestamp;
    private String context;
    private String sourceChannel;
    private String chatType;
    private String replyToMessageId;
    private Long updateId;
}
