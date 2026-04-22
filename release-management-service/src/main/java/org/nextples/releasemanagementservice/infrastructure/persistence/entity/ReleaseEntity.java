package org.nextples.releasemanagementservice.infrastructure.persistence.entity;

import org.nextples.releasemanagementservice.domain.model.ReleaseFailureReason;
import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "releases")
public class ReleaseEntity {

    @Id
    private UUID id;

    @Column(name = "release_version", nullable = false, unique = true)
    private String releaseVersion;

    @Column(name = "release_fingerprint", nullable = false)
    private String releaseFingerprint;

    @Column(nullable = false)
    private String environment;

    @Column(name = "actor_telegram_user_id", length = 64)
    private String actorTelegramUserId;

    @Column(name = "chat_id", length = 128)
    private String chatId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReleaseStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "failure_reason")
    private ReleaseFailureReason failureReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
