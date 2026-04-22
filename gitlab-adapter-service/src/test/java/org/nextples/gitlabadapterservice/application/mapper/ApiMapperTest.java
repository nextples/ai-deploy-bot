package org.nextples.gitlabadapterservice.application.mapper;

import org.nextples.gitlabadapterservice.api.dto.request.InitiateReleaseRequest;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineFailureLogsResponse;
import org.nextples.gitlabadapterservice.api.dto.response.InitiateReleaseResponse;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineJobsResponse;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineStatusResponse;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.model.JobInfo;
import org.nextples.gitlabadapterservice.domain.model.PipelineFailureLogs;
import org.nextples.gitlabadapterservice.domain.model.PipelineInfo;
import org.nextples.gitlabadapterservice.domain.model.PipelineJobLog;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiMapperTest {

    private final ApiMapper apiMapper = new ApiMapper();

    @Test
    void shouldMapInitiateRequestToCommand() {
        InitiateReleaseRequest request = InitiateReleaseRequest.builder()
                .projectIdOrPath("group/infrastructure")
                .ref("master")
                .deployEnvironment("test")
                .releaseId("release-1")
                .releaseFingerprint("fp-1")
                .backendImageRef("backend@sha256:1")
                .frontendImageRef("frontend@sha256:2")
                .neuralImageRef("neural@sha256:3")
                .build();

        var command = apiMapper.toCommand(request, GitLabRequestContext.system("corr-1"));

        assertThat(command.getProjectIdOrPath()).isEqualTo("group/infrastructure");
        assertThat(command.getRef()).isEqualTo("master");
        assertThat(command.getVariables().getDeployEnvironment()).isEqualTo("test");
        assertThat(command.getVariables().getReleaseId()).isEqualTo("release-1");
        assertThat(command.getRequestContext().authMode().name()).isEqualTo("SYSTEM");
    }

    @Test
    void shouldMapPipelineInfoToApiResponses() {
        PipelineInfo pipelineInfo = PipelineInfo.builder()
                .id(1234L)
                .iid(77L)
                .projectId(99L)
                .status("running")
                .ref("master")
                .sha("abc123")
                .webUrl(URI.create("https://gitlab.example.local/pipeline/1234"))
                .createdAt(Instant.parse("2026-04-11T12:00:00Z"))
                .updatedAt(Instant.parse("2026-04-11T12:01:00Z"))
                .finishedAt(null)
                .build();

        InitiateReleaseResponse initiateResponse = apiMapper.toInitiateReleaseResponse(pipelineInfo);
        PipelineStatusResponse statusResponse = apiMapper.toPipelineStatusResponse(pipelineInfo);

        assertThat(initiateResponse.isCreated()).isTrue();
        assertThat(initiateResponse.getPipelineId()).isEqualTo(1234L);
        assertThat(statusResponse.getProjectId()).isEqualTo(99L);
        assertThat(statusResponse.getStatus()).isEqualTo("running");
        assertThat(statusResponse.getWebUrl()).contains("/pipeline/1234");
    }

    @Test
    void shouldMapJobInfosToJobsResponse() {
        JobInfo jobInfo = JobInfo.builder()
                .id(987L)
                .name("deploy_test_api")
                .stage("deploy")
                .status("running")
                .allowFailure(false)
                .webUrl(URI.create("https://gitlab.example.local/jobs/987"))
                .startedAt(Instant.parse("2026-04-11T12:00:15Z"))
                .build();

        PipelineJobsResponse response = apiMapper.toPipelineJobsResponse(1234L, List.of(jobInfo));

        assertThat(response.getPipelineId()).isEqualTo(1234L);
        assertThat(response.getJobs()).hasSize(1);
        assertThat(response.getJobs().get(0).getJobId()).isEqualTo(987L);
    }

    @Test
    void shouldMapPipelineFailureLogsToApiResponse() {
        PipelineFailureLogs pipelineFailureLogs = PipelineFailureLogs.builder()
                .pipelineId(1234L)
                .projectId(99L)
                .status("failed")
                .jobs(List.of(PipelineJobLog.builder()
                        .jobId(987L)
                        .name("deploy_test_api")
                        .stage("deploy")
                        .status("failed")
                        .allowFailure(false)
                        .webUrl(URI.create("https://gitlab.example.local/jobs/987"))
                        .startedAt(Instant.parse("2026-04-11T12:00:15Z"))
                        .finishedAt(Instant.parse("2026-04-11T12:02:00Z"))
                        .traceAvailable(true)
                        .trace("job trace")
                        .build()))
                .build();

        PipelineFailureLogsResponse response = apiMapper.toPipelineFailureLogsResponse(pipelineFailureLogs);

        assertThat(response.getPipelineId()).isEqualTo(1234L);
        assertThat(response.getProjectId()).isEqualTo(99L);
        assertThat(response.getStatus()).isEqualTo("failed");
        assertThat(response.getJobs()).hasSize(1);
        assertThat(response.getJobs().get(0).getJobId()).isEqualTo(987L);
        assertThat(response.getJobs().get(0).getTraceAvailable()).isTrue();
        assertThat(response.getJobs().get(0).getTrace()).isEqualTo("job trace");
    }
}
