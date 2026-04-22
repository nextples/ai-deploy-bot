package org.nextples.releasemanagementservice.api.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ReleaseItemResponse {

    String serviceKey;
    String projectPath;
    Long pipelineId;
    Long jobId;
    String jobName;
    String ref;
    String sha;
    String imageRepository;
    String imageTag;
    String imageDigest;
    String imageRef;
    String fallbackRef;
    Instant builtAt;
}
