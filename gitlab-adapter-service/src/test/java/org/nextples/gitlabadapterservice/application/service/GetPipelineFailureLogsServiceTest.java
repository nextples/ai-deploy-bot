package org.nextples.gitlabadapterservice.application.service;

import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.config.GitLabProperties;
import org.nextples.gitlabadapterservice.domain.exception.GitLabClientException;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.model.JobInfo;
import org.nextples.gitlabadapterservice.domain.model.PipelineFailureLogs;
import org.nextples.gitlabadapterservice.domain.model.PipelineInfo;
import org.nextples.gitlabadapterservice.domain.port.GitLabPipelinePort;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetPipelineFailureLogsServiceTest {

    private static final GitLabRequestContext SYSTEM_CONTEXT = GitLabRequestContext.system("corr-1");

    private final GitLabPipelinePort gitLabPipelinePort = Mockito.mock(GitLabPipelinePort.class);
    private final GitLabProperties gitLabProperties = new GitLabProperties();

    private GetPipelineFailureLogsService service;

    @BeforeEach
    void setUp() {
        gitLabProperties.setInfrastructureProjectIdOrPath("group/infrastructure");
        service = new GetPipelineFailureLogsService(gitLabPipelinePort, gitLabProperties);
    }

    @Test
    void shouldFilterOnlyFailedJobsWhenIncludeSuccessfulJobsIsFalse() {
        when(gitLabPipelinePort.getPipeline("group/infrastructure", 1234L, SYSTEM_CONTEXT)).thenReturn(pipelineInfo());
        when(gitLabPipelinePort.getPipelineJobs("group/infrastructure", 1234L, SYSTEM_CONTEXT)).thenReturn(List.of(
                jobInfo(987L, "deploy_test_api", "failed"),
                jobInfo(988L, "health_check", "success")
        ));
        when(gitLabPipelinePort.getJobTrace("group/infrastructure", 987L, SYSTEM_CONTEXT)).thenReturn("failed trace");

        PipelineFailureLogs result = service.getByPipelineId(1234L, null, false, SYSTEM_CONTEXT);

        assertThat(result.getJobs()).hasSize(1);
        assertThat(result.getJobs().get(0).getJobId()).isEqualTo(987L);
        assertThat(result.getJobs().get(0).getTrace()).isEqualTo("failed trace");
        verify(gitLabPipelinePort, never()).getJobTrace("group/infrastructure", 988L, SYSTEM_CONTEXT);
    }

    @Test
    void shouldReturnAggregateResponseWithAllJobsWhenRequested() {
        when(gitLabPipelinePort.getPipeline("custom/project", 1234L, SYSTEM_CONTEXT)).thenReturn(pipelineInfo());
        when(gitLabPipelinePort.getPipelineJobs("custom/project", 1234L, SYSTEM_CONTEXT)).thenReturn(List.of(
                jobInfo(987L, "deploy_test_api", "failed"),
                jobInfo(988L, "smoke_check", "success")
        ));
        when(gitLabPipelinePort.getJobTrace("custom/project", 987L, SYSTEM_CONTEXT)).thenReturn("failed trace");
        when(gitLabPipelinePort.getJobTrace("custom/project", 988L, SYSTEM_CONTEXT)).thenReturn("success trace");

        PipelineFailureLogs result = service.getByPipelineId(1234L, "custom/project", true, SYSTEM_CONTEXT);

        assertThat(result.getPipelineId()).isEqualTo(1234L);
        assertThat(result.getProjectId()).isEqualTo(99L);
        assertThat(result.getStatus()).isEqualTo("failed");
        assertThat(result.getJobs()).hasSize(2);
        assertThat(result.getJobs()).extracting("jobId").containsExactly(987L, 988L);
        assertThat(result.getJobs()).allMatch(job -> job.isTraceAvailable());
    }

    @Test
    void shouldContinueWhenTraceRetrievalFailsForSingleJob() {
        when(gitLabPipelinePort.getPipeline("group/infrastructure", 1234L, SYSTEM_CONTEXT)).thenReturn(pipelineInfo());
        when(gitLabPipelinePort.getPipelineJobs("group/infrastructure", 1234L, SYSTEM_CONTEXT)).thenReturn(List.of(
                jobInfo(987L, "deploy_test_api", "failed"),
                jobInfo(988L, "deploy_test_frontend", "failed")
        ));
        when(gitLabPipelinePort.getJobTrace("group/infrastructure", 987L, SYSTEM_CONTEXT)).thenReturn("trace 987");
        when(gitLabPipelinePort.getJobTrace("group/infrastructure", 988L, SYSTEM_CONTEXT)).thenThrow(new GitLabClientException(
                ErrorCodes.GITLAB_SERVER_ERROR,
                "GitLab is unavailable or returned an internal error",
                "downstream 500",
                HttpStatus.BAD_GATEWAY
        ));

        PipelineFailureLogs result = service.getByPipelineId(1234L, null, false, SYSTEM_CONTEXT);

        assertThat(result.getJobs()).hasSize(2);
        assertThat(result.getJobs().get(0).isTraceAvailable()).isTrue();
        assertThat(result.getJobs().get(1).isTraceAvailable()).isFalse();
        assertThat(result.getJobs().get(1).getTrace()).isNull();
        assertThat(result.getJobs().get(1).getTraceErrorMessage()).contains("JOB_TRACE_RETRIEVAL_FAILED");
    }

    @Test
    void shouldReturnEmptyJobsWhenJobsEndpointReturnsNotFound() {
        when(gitLabPipelinePort.getPipeline("group/infrastructure", 1234L, SYSTEM_CONTEXT)).thenReturn(pipelineInfo());
        when(gitLabPipelinePort.getPipelineJobs("group/infrastructure", 1234L, SYSTEM_CONTEXT)).thenThrow(new GitLabClientException(
                ErrorCodes.GITLAB_RESOURCE_NOT_FOUND,
                "Requested GitLab resource was not found",
                "jobs missing",
                HttpStatus.NOT_FOUND
        ));

        PipelineFailureLogs result = service.getByPipelineId(1234L, null, false, SYSTEM_CONTEXT);

        assertThat(result.getPipelineId()).isEqualTo(1234L);
        assertThat(result.getJobs()).isEmpty();
        verify(gitLabPipelinePort, never()).getJobTrace(eq("group/infrastructure"), anyLong(), eq(SYSTEM_CONTEXT));
    }

    private PipelineInfo pipelineInfo() {
        return PipelineInfo.builder()
                .id(1234L)
                .projectId(99L)
                .status("failed")
                .ref("master")
                .createdAt(Instant.parse("2026-04-11T12:00:00Z"))
                .build();
    }

    private JobInfo jobInfo(long id, String name, String status) {
        return JobInfo.builder()
                .id(id)
                .name(name)
                .stage("deploy")
                .status(status)
                .allowFailure(false)
                .webUrl(URI.create("https://gitlab.example.local/jobs/" + id))
                .startedAt(Instant.parse("2026-04-11T12:00:15Z"))
                .finishedAt(Instant.parse("2026-04-11T12:02:00Z"))
                .build();
    }
}
