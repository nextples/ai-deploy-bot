package org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PipelineFailureLogsResponse {

    private Long pipelineId;
    private Long projectId;
    private String status;
    private List<PipelineJobLogResponse> jobs;
}
