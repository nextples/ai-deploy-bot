package org.nextples.intentprocessor.context.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class ConversationContextSnapshot {

    Long version;
    String scopeKey;
    String sourceChannel;
    String chatId;
    String telegramUserId;
    String chatType;
    String lastCommandType;
    String lastReleaseVersion;
    Long lastPipelineId;
    String lastDeploymentId;
    String lastEnvironment;
    String lastResultStatus;
    String activeReleaseVersion;
    Long activePipelineId;
    String activeDeploymentId;
    String activeStatus;
    String lastMessageId;
    String lastReplyToMessageId;
    Long lastUpdateId;
    String lastCorrelationId;
    Instant updatedAt;
}
