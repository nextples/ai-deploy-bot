package org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CreateDeployPipelineRequest {

    String ref;
    String deployEnvironment;
    String releaseId;
    String releaseFingerprint;
    String backendImageRef;
    String frontendImageRef;
    String neuralImageRef;
}
