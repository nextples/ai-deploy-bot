package org.nextples.releasemanagementservice.infrastructure.persistence.entity;

import org.nextples.releasemanagementservice.domain.model.ServiceKey;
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
@Table(name = "release_items")
public class ReleaseItemEntity {

    @Id
    private UUID id;

    @Column(name = "release_id", nullable = false)
    private UUID releaseId;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_key", nullable = false)
    private ServiceKey serviceKey;

    @Column(name = "project_path", nullable = false)
    private String projectPath;

    @Column(name = "pipeline_id", nullable = false)
    private Long pipelineId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "job_name", nullable = false)
    private String jobName;

    @Column(nullable = false)
    private String ref;

    @Column(nullable = false)
    private String sha;

    @Column(name = "image_repository", nullable = false)
    private String imageRepository;

    @Column(name = "image_tag", nullable = false)
    private String imageTag;

    @Column(name = "image_digest")
    private String imageDigest;

    @Column(name = "image_ref", nullable = false)
    private String imageRef;

    @Column(name = "fallback_ref")
    private String fallbackRef;

    @Column(name = "built_at", nullable = false)
    private Instant builtAt;
}
