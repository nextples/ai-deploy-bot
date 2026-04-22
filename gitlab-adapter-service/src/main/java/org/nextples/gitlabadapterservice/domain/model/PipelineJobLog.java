package org.nextples.gitlabadapterservice.domain.model;

import java.net.URI;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineJobLog {

    Long jobId;
    String name;
    String stage;
    String status;
    boolean allowFailure;
    URI webUrl;
    Instant startedAt;
    Instant finishedAt;
    boolean traceAvailable;
    String trace;
    String traceErrorMessage;
}
