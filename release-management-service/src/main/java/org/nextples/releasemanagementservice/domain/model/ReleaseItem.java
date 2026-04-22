package org.nextples.releasemanagementservice.domain.model;

import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ReleaseItem {

    UUID id;
    UUID releaseId;
    ServiceKey serviceKey;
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
