package org.nextples.releasemanagementservice.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PipelineUpdatedEventRequest {

    @NotNull
    private Long projectId;

    @NotNull
    private Long pipelineId;

    @NotBlank
    private String status;

    private String ref;
    private String sha;
    private Instant createdAt;
    private Instant finishedAt;
    private String eventType;
}
