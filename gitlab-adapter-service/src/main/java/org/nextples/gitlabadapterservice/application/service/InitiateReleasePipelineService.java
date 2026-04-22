package org.nextples.gitlabadapterservice.application.service;

import org.nextples.gitlabadapterservice.config.GitLabProperties;
import org.nextples.gitlabadapterservice.domain.exception.GitLabClientException;
import org.nextples.gitlabadapterservice.domain.exception.PipelineCreationException;
import org.nextples.gitlabadapterservice.domain.model.PipelineInfo;
import org.nextples.gitlabadapterservice.domain.model.ReleasePipelineCommand;
import org.nextples.gitlabadapterservice.domain.port.GitLabPipelinePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class InitiateReleasePipelineService {

    private final GitLabPipelinePort gitLabPipelinePort;
    private final GitLabProperties gitLabProperties;

    public PipelineInfo initiate(ReleasePipelineCommand requestedCommand) {
        ReleasePipelineCommand command = ReleasePipelineCommand.builder()
                .projectIdOrPath(resolveProjectIdOrPath(requestedCommand.getProjectIdOrPath()))
                .ref(resolveRef(requestedCommand.getRef()))
                .variables(requestedCommand.getVariables())
                .requestContext(requestedCommand.getRequestContext())
                .build();
        try {
            return gitLabPipelinePort.createPipeline(command);
        } catch (GitLabClientException exception) {
            throw new PipelineCreationException(exception.getDetails(), exception.getStatus());
        }
    }

    private String resolveProjectIdOrPath(String projectIdOrPath) {
        return StringUtils.hasText(projectIdOrPath)
                ? projectIdOrPath
                : gitLabProperties.getInfrastructureProjectIdOrPath();
    }

    private String resolveRef(String ref) {
        return StringUtils.hasText(ref) ? ref : gitLabProperties.getDefaultRef();
    }
}
