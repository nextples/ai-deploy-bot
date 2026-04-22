package org.nextples.gitlabadapterservice.application.mapper;

import org.nextples.gitlabadapterservice.api.dto.request.InitiateReleaseRequest;
import org.nextples.gitlabadapterservice.api.dto.response.BuildManifestResponse;
import org.nextples.gitlabadapterservice.api.dto.response.InitiateReleaseResponse;
import org.nextples.gitlabadapterservice.api.dto.response.JobResponse;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineFailureLogsResponse;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineJobLogResponse;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineJobsResponse;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineStatusResponse;
import org.nextples.gitlabadapterservice.domain.model.BuildManifest;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.model.JobInfo;
import org.nextples.gitlabadapterservice.domain.model.PipelineFailureLogs;
import org.nextples.gitlabadapterservice.domain.model.PipelineInfo;
import org.nextples.gitlabadapterservice.domain.model.PipelineJobLog;
import org.nextples.gitlabadapterservice.domain.model.ReleasePipelineCommand;
import org.nextples.gitlabadapterservice.domain.model.ReleasePipelineVariables;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ApiMapper {

    public ReleasePipelineCommand toCommand(InitiateReleaseRequest request, GitLabRequestContext requestContext) {
        return ReleasePipelineCommand.builder()
                .projectIdOrPath(request.getProjectIdOrPath())
                .ref(request.getRef())
                .variables(ReleasePipelineVariables.builder()
                        .deployEnvironment(request.getDeployEnvironment())
                        .releaseId(request.getReleaseId())
                        .releaseFingerprint(request.getReleaseFingerprint())
                        .backendImageRef(request.getBackendImageRef())
                        .frontendImageRef(request.getFrontendImageRef())
                        .neuralImageRef(request.getNeuralImageRef())
                        .build())
                .requestContext(requestContext)
                .build();
    }

    public InitiateReleaseResponse toInitiateReleaseResponse(PipelineInfo pipelineInfo) {
        return InitiateReleaseResponse.builder()
                .created(true)
                .pipelineId(pipelineInfo.getId())
                .pipelineIid(pipelineInfo.getIid())
                .projectId(pipelineInfo.getProjectId())
                .status(pipelineInfo.getStatus())
                .ref(pipelineInfo.getRef())
                .webUrl(pipelineInfo.getWebUrl() != null ? pipelineInfo.getWebUrl().toString() : null)
                .createdAt(pipelineInfo.getCreatedAt())
                .build();
    }

    public BuildManifestResponse toBuildManifestResponse(BuildManifest buildManifest) {
        return BuildManifestResponse.builder()
                .service(buildManifest.getService())
                .projectPath(buildManifest.getProjectPath())
                .pipelineId(buildManifest.getPipelineId())
                .jobId(buildManifest.getJobId())
                .jobName(buildManifest.getJobName())
                .ref(buildManifest.getRef())
                .sha(buildManifest.getSha())
                .imageRepository(buildManifest.getImageRepository())
                .imageTag(buildManifest.getImageTag())
                .imageDigest(buildManifest.getImageDigest())
                .imageRef(buildManifest.getImageRef())
                .fallbackRef(buildManifest.getFallbackRef())
                .builtAt(buildManifest.getBuiltAt())
                .build();
    }

    public PipelineStatusResponse toPipelineStatusResponse(PipelineInfo pipelineInfo) {
        return PipelineStatusResponse.builder()
                .pipelineId(pipelineInfo.getId())
                .projectId(pipelineInfo.getProjectId())
                .status(pipelineInfo.getStatus())
                .ref(pipelineInfo.getRef())
                .sha(pipelineInfo.getSha())
                .webUrl(pipelineInfo.getWebUrl() != null ? pipelineInfo.getWebUrl().toString() : null)
                .createdAt(pipelineInfo.getCreatedAt())
                .updatedAt(pipelineInfo.getUpdatedAt())
                .finishedAt(pipelineInfo.getFinishedAt())
                .build();
    }

    public PipelineJobsResponse toPipelineJobsResponse(long pipelineId, List<JobInfo> jobs) {
        return PipelineJobsResponse.builder()
                .pipelineId(pipelineId)
                .jobs(jobs.stream().map(this::toJobResponse).toList())
                .build();
    }

    public PipelineFailureLogsResponse toPipelineFailureLogsResponse(PipelineFailureLogs pipelineFailureLogs) {
        return PipelineFailureLogsResponse.builder()
                .pipelineId(pipelineFailureLogs.getPipelineId())
                .projectId(pipelineFailureLogs.getProjectId())
                .status(pipelineFailureLogs.getStatus())
                .jobs(pipelineFailureLogs.getJobs().stream().map(this::toPipelineJobLogResponse).toList())
                .build();
    }

    private JobResponse toJobResponse(JobInfo jobInfo) {
        return JobResponse.builder()
                .jobId(jobInfo.getId())
                .name(jobInfo.getName())
                .stage(jobInfo.getStage())
                .status(jobInfo.getStatus())
                .allowFailure(jobInfo.isAllowFailure())
                .webUrl(jobInfo.getWebUrl() != null ? jobInfo.getWebUrl().toString() : null)
                .startedAt(jobInfo.getStartedAt())
                .finishedAt(jobInfo.getFinishedAt())
                .build();
    }

    private PipelineJobLogResponse toPipelineJobLogResponse(PipelineJobLog pipelineJobLog) {
        return PipelineJobLogResponse.builder()
                .jobId(pipelineJobLog.getJobId())
                .name(pipelineJobLog.getName())
                .stage(pipelineJobLog.getStage())
                .status(pipelineJobLog.getStatus())
                .allowFailure(pipelineJobLog.isAllowFailure())
                .webUrl(pipelineJobLog.getWebUrl() != null ? pipelineJobLog.getWebUrl().toString() : null)
                .startedAt(pipelineJobLog.getStartedAt())
                .finishedAt(pipelineJobLog.getFinishedAt())
                .traceAvailable(pipelineJobLog.isTraceAvailable())
                .trace(pipelineJobLog.getTrace())
                .traceErrorMessage(pipelineJobLog.getTraceErrorMessage())
                .build();
    }
}
