package org.nextples.releasemanagementservice.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineState {

    Long pipelineId;
    String status;
    String ref;
    String sha;
    String webUrl;
    Instant createdAt;
    Instant updatedAt;
    Instant finishedAt;
}
