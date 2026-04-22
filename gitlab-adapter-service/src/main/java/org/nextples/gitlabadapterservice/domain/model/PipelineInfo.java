package org.nextples.gitlabadapterservice.domain.model;

import java.net.URI;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineInfo {

    Long id;
    Long iid;
    Long projectId;
    String status;
    String ref;
    String sha;
    URI webUrl;
    Instant createdAt;
    Instant updatedAt;
    Instant finishedAt;
}
