package org.nextples.intentprocessor.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import lombok.Data;

@Data
public class ProcessingRequest {

    @NotBlank
    private String telegramUserId;

    @NotBlank
    private String chatId;

    private String messageId;

    @NotBlank
    private String text;

    private String correlationId;

    private Instant timestamp;

    private String context;

    private String sourceChannel;

    private String chatType;

    private String replyToMessageId;

    private Long updateId;
}
