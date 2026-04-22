package org.nextples.releasemanagementservice.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class Release {

    UUID id;
    String releaseVersion;
    String releaseFingerprint;
    String environment;
    String actorTelegramUserId;
    String chatId;
    ReleaseStatus status;
    ReleaseFailureReason failureReason;
    Instant createdAt;
    Instant updatedAt;
    List<ReleaseItem> items;
}
