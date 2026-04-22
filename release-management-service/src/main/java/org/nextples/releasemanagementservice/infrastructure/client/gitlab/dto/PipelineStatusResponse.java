package org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PipelineStatusResponse {

    private Long pipelineId;
    private Long projectId;
    private String status;
    private String ref;
    private String sha;
    private String webUrl;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant finishedAt;
}
