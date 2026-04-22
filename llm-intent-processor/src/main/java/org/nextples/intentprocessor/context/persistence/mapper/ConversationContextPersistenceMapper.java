package org.nextples.intentprocessor.context.persistence.mapper;

import org.nextples.intentprocessor.context.model.ConversationContextSnapshot;
import org.nextples.intentprocessor.context.persistence.entity.ConversationContextSnapshotEntity;
import org.springframework.stereotype.Component;

@Component
public class ConversationContextPersistenceMapper {

    public ConversationContextSnapshotEntity toEntity(ConversationContextSnapshot snapshot) {
        ConversationContextSnapshotEntity entity = new ConversationContextSnapshotEntity();
        entity.setScopeKey(snapshot.getScopeKey());
        entity.setVersion(snapshot.getVersion());
        entity.setSourceChannel(snapshot.getSourceChannel());
        entity.setChatId(snapshot.getChatId());
        entity.setTelegramUserId(snapshot.getTelegramUserId());
        entity.setChatType(snapshot.getChatType());
        entity.setLastCommandType(snapshot.getLastCommandType());
        entity.setLastReleaseVersion(snapshot.getLastReleaseVersion());
        entity.setLastPipelineId(snapshot.getLastPipelineId());
        entity.setLastDeploymentId(snapshot.getLastDeploymentId());
        entity.setLastEnvironment(snapshot.getLastEnvironment());
        entity.setLastResultStatus(snapshot.getLastResultStatus());
        entity.setActiveReleaseVersion(snapshot.getActiveReleaseVersion());
        entity.setActivePipelineId(snapshot.getActivePipelineId());
        entity.setActiveDeploymentId(snapshot.getActiveDeploymentId());
        entity.setActiveStatus(snapshot.getActiveStatus());
        entity.setLastMessageId(snapshot.getLastMessageId());
        entity.setLastReplyToMessageId(snapshot.getLastReplyToMessageId());
        entity.setLastUpdateId(snapshot.getLastUpdateId());
        entity.setLastCorrelationId(snapshot.getLastCorrelationId());
        entity.setUpdatedAt(snapshot.getUpdatedAt());
        return entity;
    }

    public ConversationContextSnapshot toModel(ConversationContextSnapshotEntity entity) {
        return ConversationContextSnapshot.builder()
                .scopeKey(entity.getScopeKey())
                .version(entity.getVersion())
                .sourceChannel(entity.getSourceChannel())
                .chatId(entity.getChatId())
                .telegramUserId(entity.getTelegramUserId())
                .chatType(entity.getChatType())
                .lastCommandType(entity.getLastCommandType())
                .lastReleaseVersion(entity.getLastReleaseVersion())
                .lastPipelineId(entity.getLastPipelineId())
                .lastDeploymentId(entity.getLastDeploymentId())
                .lastEnvironment(entity.getLastEnvironment())
                .lastResultStatus(entity.getLastResultStatus())
                .activeReleaseVersion(entity.getActiveReleaseVersion())
                .activePipelineId(entity.getActivePipelineId())
                .activeDeploymentId(entity.getActiveDeploymentId())
                .activeStatus(entity.getActiveStatus())
                .lastMessageId(entity.getLastMessageId())
                .lastReplyToMessageId(entity.getLastReplyToMessageId())
                .lastUpdateId(entity.getLastUpdateId())
                .lastCorrelationId(entity.getLastCorrelationId())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
