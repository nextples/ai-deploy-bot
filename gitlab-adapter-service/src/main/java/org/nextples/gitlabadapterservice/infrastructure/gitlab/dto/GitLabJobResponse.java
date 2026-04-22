package org.nextples.gitlabadapterservice.infrastructure.gitlab.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.net.URI;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class GitLabJobResponse {

    private Long id;
    private String name;
    private String stage;
    private String status;
    private boolean allowFailure;
    private URI webUrl;
    private Instant startedAt;
    private Instant finishedAt;
}
