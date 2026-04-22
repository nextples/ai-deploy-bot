package org.nextples.gitlabadapterservice.domain.port;

import org.nextples.gitlabadapterservice.domain.model.JobInfo;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.model.PipelineInfo;
import org.nextples.gitlabadapterservice.domain.model.ReleasePipelineCommand;
import java.util.List;

public interface GitLabPipelinePort {

    PipelineInfo createPipeline(ReleasePipelineCommand command);

    PipelineInfo getPipeline(String projectIdOrPath, long pipelineId, GitLabRequestContext requestContext);

    List<JobInfo> getPipelineJobs(String projectIdOrPath, long pipelineId, GitLabRequestContext requestContext);

    String getJobTrace(String projectIdOrPath, long jobId, GitLabRequestContext requestContext);

    String getLatestSuccessfulJobArtifact(
            String projectIdOrPath,
            String ref,
            String jobName,
            String artifactPath,
            GitLabRequestContext requestContext
    );
}
