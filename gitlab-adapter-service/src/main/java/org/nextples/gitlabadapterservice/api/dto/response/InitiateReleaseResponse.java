package org.nextples.gitlabadapterservice.api.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class InitiateReleaseResponse {

    boolean created;
    Long pipelineId;
    Long pipelineIid;
    Long projectId;
    String status;
    String ref;
    String webUrl;
    Instant createdAt;
}
