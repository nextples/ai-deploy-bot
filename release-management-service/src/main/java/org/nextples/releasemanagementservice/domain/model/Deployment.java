package org.nextples.releasemanagementservice.domain.model;

import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class Deployment {

    UUID id;
    UUID releaseId;
    Long pipelineId;
    DeploymentStatus status;
    ReleaseFailureReason failureReason;
    Instant requestedAt;
    Instant startedAt;
    Instant finishedAt;
    Instant updatedAt;
}
