package org.nextples.gitlabadapterservice.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ReleasePipelineVariables {

    String deployEnvironment;
    String releaseId;
    String releaseFingerprint;
    String backendImageRef;
    String frontendImageRef;
    String neuralImageRef;
}
