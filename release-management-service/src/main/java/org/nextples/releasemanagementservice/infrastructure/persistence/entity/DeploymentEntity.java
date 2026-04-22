package org.nextples.releasemanagementservice.infrastructure.persistence.entity;

import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import org.nextples.releasemanagementservice.domain.model.ReleaseFailureReason;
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
@Table(name = "deployments")
public class DeploymentEntity {

    @Id
    private UUID id;

    @Column(name = "release_id", nullable = false, unique = true)
    private UUID releaseId;

    @Column(name = "pipeline_id", nullable = false, unique = true)
    private Long pipelineId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeploymentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "failure_reason")
    private ReleaseFailureReason failureReason;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
