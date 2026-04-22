package org.nextples.gitlabadapterservice.infrastructure.gitlab.adapter;

import org.nextples.gitlabadapterservice.domain.model.JobInfo;
import org.nextples.gitlabadapterservice.domain.model.PipelineInfo;
import org.nextples.gitlabadapterservice.domain.model.ReleasePipelineCommand;
import org.nextples.gitlabadapterservice.domain.port.GitLabPipelinePort;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.client.GitLabRestClient;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.mapper.GitLabMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GitLabPipelineAdapter implements GitLabPipelinePort {

    private final GitLabRestClient gitLabRestClient;
    private final GitLabMapper gitLabMapper;

    @Override
    public PipelineInfo createPipeline(ReleasePipelineCommand command) {
        return gitLabMapper.toPipelineInfo(
                gitLabRestClient.createPipeline(
                        command.getProjectIdOrPath(),
                        gitLabMapper.toCreatePipelineRequest(command),
                        command.getRequestContext()
                )
        );
    }

    @Override
    public PipelineInfo getPipeline(String projectIdOrPath, long pipelineId, org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext requestContext) {
        return gitLabMapper.toPipelineInfo(gitLabRestClient.getPipeline(projectIdOrPath, pipelineId, requestContext));
    }

    @Override
    public List<JobInfo> getPipelineJobs(String projectIdOrPath, long pipelineId, org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext requestContext) {
        return gitLabMapper.toJobInfos(gitLabRestClient.getPipelineJobs(projectIdOrPath, pipelineId, requestContext));
    }

    @Override
    public String getJobTrace(String projectIdOrPath, long jobId, org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext requestContext) {
        return gitLabRestClient.getJobTrace(projectIdOrPath, jobId, requestContext);
    }

    @Override
    public String getLatestSuccessfulJobArtifact(
            String projectIdOrPath,
            String ref,
            String jobName,
            String artifactPath,
            org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext requestContext
    ) {
        return gitLabRestClient.getLatestSuccessfulJobArtifact(projectIdOrPath, ref, jobName, artifactPath, requestContext);
    }
}
