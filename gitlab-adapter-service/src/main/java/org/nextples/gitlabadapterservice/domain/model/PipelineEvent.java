package org.nextples.gitlabadapterservice.domain.model;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineEvent {

    String eventType;
    Long projectId;
    Long pipelineId;
    String status;
    String ref;
    String sha;
    Instant createdAt;
    Instant finishedAt;
    String rawObjectKind;
}
