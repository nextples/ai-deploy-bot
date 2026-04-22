package org.nextples.releasemanagementservice.api.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ReleaseResponse {

    UUID releaseId;
    String releaseVersion;
    String releaseFingerprint;
    String environment;
    String actorTelegramUserId;
    String status;
    String failureReason;
    Instant createdAt;
    Instant updatedAt;
    List<ReleaseItemResponse> items;
}
