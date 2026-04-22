package org.nextples.releasemanagementservice.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineUpdatedEvent {

    Long projectId;
    Long pipelineId;
    String status;
    String ref;
    String sha;
    Instant createdAt;
    Instant finishedAt;
    String eventType;
}
