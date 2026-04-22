package org.nextples.gitlabadapterservice.application.service;

import org.nextples.gitlabadapterservice.config.GitLabProperties;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.model.PipelineInfo;
import org.nextples.gitlabadapterservice.domain.port.GitLabPipelinePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetPipelineStatusService {

    private final GitLabPipelinePort gitLabPipelinePort;
    private final GitLabProperties gitLabProperties;

    public PipelineInfo getById(long pipelineId, GitLabRequestContext requestContext) {
        return gitLabPipelinePort.getPipeline(gitLabProperties.getInfrastructureProjectIdOrPath(), pipelineId, requestContext);
    }
}
