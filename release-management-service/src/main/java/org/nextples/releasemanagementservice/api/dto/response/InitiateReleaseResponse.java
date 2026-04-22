package org.nextples.releasemanagementservice.api.dto.response;

import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class InitiateReleaseResponse {

    UUID releaseId;
    String releaseVersion;
    String releaseFingerprint;
    String actorTelegramUserId;
    String status;
    DeploymentResponse deployment;
    List<ReleaseItemResponse> items;
}
