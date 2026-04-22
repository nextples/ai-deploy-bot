package org.nextples.gitlabadapterservice.api.dto.response;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineJobsResponse {

    Long pipelineId;
    List<JobResponse> jobs;
}
