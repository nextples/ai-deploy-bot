package org.nextples.gitlabadapterservice.api.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineStatusResponse {
    Long pipelineId;
    Long projectId;
    String status;
    String ref;
    String sha;
    String webUrl;
    Instant createdAt;
    Instant updatedAt;
    Instant finishedAt;
}
