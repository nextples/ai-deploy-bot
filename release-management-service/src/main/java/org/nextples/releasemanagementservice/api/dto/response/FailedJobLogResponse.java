package org.nextples.releasemanagementservice.api.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FailedJobLogResponse {

    Long jobId;
    String jobName;
    String stage;
    String status;
    boolean allowFailure;
    String webUrl;
    Instant startedAt;
    Instant finishedAt;
    boolean traceAvailable;
    String trace;
    String traceErrorMessage;
    Instant createdAt;
}
