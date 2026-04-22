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
public class GitLabPipelineResponse {

    private Long id;
    private Long iid;
    private Long projectId;
    private String status;
    private String ref;
    private String sha;
    private URI webUrl;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant finishedAt;
}
