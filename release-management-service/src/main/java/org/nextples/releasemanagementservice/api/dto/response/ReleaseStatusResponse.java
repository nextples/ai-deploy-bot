package org.nextples.releasemanagementservice.api.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ReleaseStatusResponse {

    UUID releaseId;
    String releaseVersion;
    String environment;
    String status;
    String failureReason;
    Instant createdAt;
    Instant updatedAt;
    DeploymentResponse deployment;
    List<FailedJobLogResponse> failedJobs;
}
