package org.nextples.gitlabadapterservice.api.dto.response;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineFailureLogsResponse {

    Long pipelineId;
    Long projectId;
    String status;
    List<PipelineJobLogResponse> jobs;
}
