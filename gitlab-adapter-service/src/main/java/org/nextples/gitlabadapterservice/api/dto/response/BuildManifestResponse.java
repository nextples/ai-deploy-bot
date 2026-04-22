package org.nextples.gitlabadapterservice.api.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BuildManifestResponse {

    String service;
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
