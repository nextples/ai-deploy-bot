package org.nextples.intentprocessor.integration.releasemanagement.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class InitiateReleaseManagementRequest {
    String environment;
    String actorTelegramUserId;
    String chatId;
    String correlationId;
    String originalText;
    String sourceMode;
    String requestedProjectGroup;
    String releaseScope;
}
