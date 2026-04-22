package org.nextples.intentprocessor.context.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "conversation_context_snapshots")
public class ConversationContextSnapshotEntity {

    @Id
    @Column(name = "scope_key", nullable = false, length = 255)
    private String scopeKey;

    @Version
    private Long version;

    @Column(name = "source_channel", nullable = false, length = 64)
    private String sourceChannel;

    @Column(name = "chat_id", nullable = false, length = 128)
    private String chatId;

    @Column(name = "telegram_user_id", nullable = false, length = 128)
    private String telegramUserId;

    @Column(name = "chat_type", length = 64)
    private String chatType;

    @Column(name = "last_command_type", length = 64)
    private String lastCommandType;

    @Column(name = "last_release_version", length = 64)
    private String lastReleaseVersion;

    @Column(name = "last_pipeline_id")
    private Long lastPipelineId;

    @Column(name = "last_deployment_id", length = 128)
    private String lastDeploymentId;

    @Column(name = "last_environment", length = 64)
    private String lastEnvironment;

    @Column(name = "last_result_status", length = 64)
    private String lastResultStatus;

    @Column(name = "active_release_version", length = 64)
    private String activeReleaseVersion;

    @Column(name = "active_pipeline_id")
    private Long activePipelineId;

    @Column(name = "active_deployment_id", length = 128)
    private String activeDeploymentId;

    @Column(name = "active_status", length = 64)
    private String activeStatus;

    @Column(name = "last_message_id", length = 128)
    private String lastMessageId;

    @Column(name = "last_reply_to_message_id", length = 128)
    private String lastReplyToMessageId;

    @Column(name = "last_update_id")
    private Long lastUpdateId;

    @Column(name = "last_correlation_id", length = 128)
    private String lastCorrelationId;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
