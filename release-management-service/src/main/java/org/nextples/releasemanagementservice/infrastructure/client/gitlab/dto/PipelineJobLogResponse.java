package org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PipelineJobLogResponse {

    private Long jobId;
    private String name;
    private String stage;
    private String status;
    private boolean allowFailure;
    private String webUrl;
    private Instant startedAt;
    private Instant finishedAt;
    private boolean traceAvailable;
    private String trace;
    private String traceErrorMessage;
}
