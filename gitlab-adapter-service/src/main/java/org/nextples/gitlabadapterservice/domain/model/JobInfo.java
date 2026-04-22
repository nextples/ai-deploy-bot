package org.nextples.gitlabadapterservice.domain.model;

import java.net.URI;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class JobInfo {

    Long id;
    String name;
    String stage;
    String status;
    boolean allowFailure;
    URI webUrl;
    Instant startedAt;
    Instant finishedAt;
}
