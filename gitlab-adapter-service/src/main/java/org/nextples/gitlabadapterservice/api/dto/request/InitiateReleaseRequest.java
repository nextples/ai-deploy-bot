package org.nextples.gitlabadapterservice.api.dto.request;

import lombok.extern.jackson.Jacksonized;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Jacksonized
public class InitiateReleaseRequest {
    String projectIdOrPath;
    String ref;

    @NotBlank
    String deployEnvironment;

    @NotBlank
    String releaseId;

    @NotBlank
    String releaseFingerprint;

    @NotBlank
    String backendImageRef;

    @NotBlank
    String frontendImageRef;

    @NotBlank
    String neuralImageRef;
}
