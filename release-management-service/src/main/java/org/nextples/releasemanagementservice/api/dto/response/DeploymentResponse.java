package org.nextples.releasemanagementservice.api.dto.response;

import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DeploymentResponse {

    UUID deploymentId;
    Long pipelineId;
    String status;
    String failureReason;
    Instant requestedAt;
    Instant startedAt;
    Instant finishedAt;
    Instant updatedAt;
}
