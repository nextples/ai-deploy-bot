package org.nextples.gitlabadapterservice.application.service;

import org.nextples.gitlabadapterservice.config.GitLabProperties;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.model.JobInfo;
import org.nextples.gitlabadapterservice.domain.port.GitLabPipelinePort;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetPipelineJobsService {

    private final GitLabPipelinePort gitLabPipelinePort;
    private final GitLabProperties gitLabProperties;

    public List<JobInfo> getByPipelineId(long pipelineId, GitLabRequestContext requestContext) {
        return gitLabPipelinePort.getPipelineJobs(gitLabProperties.getInfrastructureProjectIdOrPath(), pipelineId, requestContext);
    }
}
