package org.nextples.gitlabadapterservice.domain.model;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PipelineFailureLogs {

    Long pipelineId;
    Long projectId;
    String status;
    List<PipelineJobLog> jobs;
}
