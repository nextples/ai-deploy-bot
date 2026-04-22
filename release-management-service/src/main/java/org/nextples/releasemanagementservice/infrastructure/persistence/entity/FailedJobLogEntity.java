package org.nextples.releasemanagementservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "failed_job_logs")
public class FailedJobLogEntity {

    @Id
    private UUID id;

    @Column(name = "deployment_id", nullable = false)
    private UUID deploymentId;

    @Column(name = "pipeline_id", nullable = false)
    private Long pipelineId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "job_name", nullable = false)
    private String jobName;

    @Column(name = "job_stage")
    private String stage;

    @Column(name = "job_status", nullable = false)
    private String status;

    @Column(name = "allow_failure", nullable = false)
    private boolean allowFailure;

    @Column(name = "job_web_url")
    private String jobWebUrl;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "trace_available", nullable = false)
    private boolean traceAvailable;

    @Column(name = "trace_text", columnDefinition = "text")
    private String trace;

    @Column(name = "trace_error_message", columnDefinition = "text")
    private String traceErrorMessage;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
