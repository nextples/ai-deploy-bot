package org.nextples.gitlabadapterservice.api.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineJobLogResponse {

    Long jobId;
    String name;
    String stage;
    String status;
    boolean allowFailure;
    String webUrl;
    Instant startedAt;
    Instant finishedAt;
    Boolean traceAvailable;
    String trace;
    String traceErrorMessage;
}
