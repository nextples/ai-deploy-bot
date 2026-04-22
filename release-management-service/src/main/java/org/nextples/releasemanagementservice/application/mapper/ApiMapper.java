package org.nextples.releasemanagementservice.application.mapper;

import org.nextples.releasemanagementservice.api.dto.request.PipelineUpdatedEventRequest;
import org.nextples.releasemanagementservice.api.dto.response.DeploymentResponse;
import org.nextples.releasemanagementservice.api.dto.response.FailedJobLogResponse;
import org.nextples.releasemanagementservice.api.dto.response.FailureLogsResponse;
import org.nextples.releasemanagementservice.api.dto.response.InitiateReleaseResponse;
import org.nextples.releasemanagementservice.api.dto.response.ReleaseItemResponse;
import org.nextples.releasemanagementservice.api.dto.response.ReleaseResponse;
import org.nextples.releasemanagementservice.api.dto.response.ReleaseStatusResponse;
import org.nextples.releasemanagementservice.application.service.ReleaseAggregate;
import org.nextples.releasemanagementservice.application.service.ReleaseStatusSnapshot;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.model.PipelineUpdatedEvent;
import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseItem;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ApiMapper {

    public InitiateReleaseResponse toInitiateReleaseResponse(ReleaseAggregate aggregate) {
        return InitiateReleaseResponse.builder()
                .releaseId(aggregate.getRelease().getId())
                .releaseVersion(aggregate.getRelease().getReleaseVersion())
                .releaseFingerprint(aggregate.getRelease().getReleaseFingerprint())
                .actorTelegramUserId(aggregate.getRelease().getActorTelegramUserId())
                .status(aggregate.getRelease().getStatus().name())
                .deployment(toDeploymentResponse(aggregate.getDeployment()))
                .items(aggregate.getRelease().getItems().stream().map(this::toReleaseItemResponse).toList())
                .build();
    }

    public ReleaseResponse toReleaseResponse(Release release) {
        return ReleaseResponse.builder()
                .releaseId(release.getId())
                .releaseVersion(release.getReleaseVersion())
                .releaseFingerprint(release.getReleaseFingerprint())
                .environment(release.getEnvironment())
                .actorTelegramUserId(release.getActorTelegramUserId())
                .status(release.getStatus().name())
                .failureReason(release.getFailureReason() != null ? release.getFailureReason().name() : null)
                .createdAt(release.getCreatedAt())
                .updatedAt(release.getUpdatedAt())
                .items(release.getItems().stream().map(this::toReleaseItemResponse).toList())
                .build();
    }

    public List<ReleaseResponse> toReleaseResponses(List<Release> releases) {
        return releases.stream().map(this::toReleaseResponse).toList();
    }

    public DeploymentResponse toDeploymentResponse(Deployment deployment) {
        if (deployment == null) {
            return null;
        }
        return DeploymentResponse.builder()
                .deploymentId(deployment.getId())
                .pipelineId(deployment.getPipelineId())
                .status(deployment.getStatus().name())
                .failureReason(deployment.getFailureReason() != null ? deployment.getFailureReason().name() : null)
                .requestedAt(deployment.getRequestedAt())
                .startedAt(deployment.getStartedAt())
                .finishedAt(deployment.getFinishedAt())
                .updatedAt(deployment.getUpdatedAt())
                .build();
    }

    public FailureLogsResponse toFailureLogsResponse(UUID releaseId, List<FailedJobLog> failedJobLogs) {
        return FailureLogsResponse.builder()
                .releaseId(releaseId)
                .jobs(failedJobLogs.stream().map(this::toFailedJobLogResponse).toList())
                .build();
    }

    public ReleaseStatusResponse toReleaseStatusResponse(ReleaseStatusSnapshot snapshot) {
        return ReleaseStatusResponse.builder()
                .releaseId(snapshot.getRelease().getId())
                .releaseVersion(snapshot.getRelease().getReleaseVersion())
                .environment(snapshot.getRelease().getEnvironment())
                .status(snapshot.getRelease().getStatus().name())
                .failureReason(snapshot.getRelease().getFailureReason() != null
                        ? snapshot.getRelease().getFailureReason().name()
                        : null)
                .createdAt(snapshot.getRelease().getCreatedAt())
                .updatedAt(snapshot.getRelease().getUpdatedAt())
                .deployment(toDeploymentResponse(snapshot.getDeployment()))
                .failedJobs(snapshot.getFailedJobLogs().stream().map(this::toFailedJobLogResponse).toList())
                .build();
    }

    public PipelineUpdatedEvent toPipelineUpdatedEvent(PipelineUpdatedEventRequest request) {
        return PipelineUpdatedEvent.builder()
                .projectId(request.getProjectId())
                .pipelineId(request.getPipelineId())
                .status(request.getStatus())
                .ref(request.getRef())
                .sha(request.getSha())
                .createdAt(request.getCreatedAt())
                .finishedAt(request.getFinishedAt())
                .eventType(request.getEventType())
                .build();
    }

    private ReleaseItemResponse toReleaseItemResponse(ReleaseItem releaseItem) {
        return ReleaseItemResponse.builder()
                .serviceKey(releaseItem.getServiceKey().getValue())
                .projectPath(releaseItem.getProjectPath())
                .pipelineId(releaseItem.getPipelineId())
                .jobId(releaseItem.getJobId())
                .jobName(releaseItem.getJobName())
                .ref(releaseItem.getRef())
                .sha(releaseItem.getSha())
                .imageRepository(releaseItem.getImageRepository())
                .imageTag(releaseItem.getImageTag())
                .imageDigest(releaseItem.getImageDigest())
                .imageRef(releaseItem.getImageRef())
                .fallbackRef(releaseItem.getFallbackRef())
                .builtAt(releaseItem.getBuiltAt())
                .build();
    }

    private FailedJobLogResponse toFailedJobLogResponse(FailedJobLog failedJobLog) {
        return FailedJobLogResponse.builder()
                .jobId(failedJobLog.getJobId())
                .jobName(failedJobLog.getJobName())
                .stage(failedJobLog.getStage())
                .status(failedJobLog.getStatus())
                .allowFailure(failedJobLog.isAllowFailure())
                .webUrl(failedJobLog.getJobWebUrl() != null ? failedJobLog.getJobWebUrl().toString() : null)
                .startedAt(failedJobLog.getStartedAt())
                .finishedAt(failedJobLog.getFinishedAt())
                .traceAvailable(failedJobLog.isTraceAvailable())
                .trace(failedJobLog.getTrace())
                .traceErrorMessage(failedJobLog.getTraceErrorMessage())
                .createdAt(failedJobLog.getCreatedAt())
                .build();
    }
}
