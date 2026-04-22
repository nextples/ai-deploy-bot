package org.nextples.releasemanagementservice.domain.model;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class FailedJobLog {

    UUID id;
    UUID deploymentId;
    Long pipelineId;
    Long jobId;
    String jobName;
    String stage;
    String status;
    boolean allowFailure;
    URI jobWebUrl;
    Instant startedAt;
    Instant finishedAt;
    boolean traceAvailable;
    String trace;
    String traceErrorMessage;
    Instant createdAt;
}
