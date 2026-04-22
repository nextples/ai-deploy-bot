package org.nextples.releasemanagementservice.infrastructure.persistence.mapper;

import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseItem;
import org.nextples.releasemanagementservice.infrastructure.persistence.entity.DeploymentEntity;
import org.nextples.releasemanagementservice.infrastructure.persistence.entity.FailedJobLogEntity;
import org.nextples.releasemanagementservice.infrastructure.persistence.entity.ReleaseEntity;
import org.nextples.releasemanagementservice.infrastructure.persistence.entity.ReleaseItemEntity;
import java.net.URI;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PersistenceMapper {

    public ReleaseEntity toReleaseEntity(Release release) {
        ReleaseEntity entity = new ReleaseEntity();
        entity.setId(release.getId());
        entity.setReleaseVersion(release.getReleaseVersion());
        entity.setReleaseFingerprint(release.getReleaseFingerprint());
        entity.setEnvironment(release.getEnvironment());
        entity.setActorTelegramUserId(release.getActorTelegramUserId());
        entity.setChatId(release.getChatId());
        entity.setStatus(release.getStatus());
        entity.setFailureReason(release.getFailureReason());
        entity.setCreatedAt(release.getCreatedAt());
        entity.setUpdatedAt(release.getUpdatedAt());
        return entity;
    }

    public Release toRelease(ReleaseEntity entity, List<ReleaseItem> items) {
        return Release.builder()
                .id(entity.getId())
                .releaseVersion(entity.getReleaseVersion())
                .releaseFingerprint(entity.getReleaseFingerprint())
                .environment(entity.getEnvironment())
                .actorTelegramUserId(entity.getActorTelegramUserId())
                .chatId(entity.getChatId())
                .status(entity.getStatus())
                .failureReason(entity.getFailureReason())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .items(items)
                .build();
    }

    public ReleaseItemEntity toReleaseItemEntity(ReleaseItem releaseItem) {
        ReleaseItemEntity entity = new ReleaseItemEntity();
        entity.setId(releaseItem.getId());
        entity.setReleaseId(releaseItem.getReleaseId());
        entity.setServiceKey(releaseItem.getServiceKey());
        entity.setProjectPath(releaseItem.getProjectPath());
        entity.setPipelineId(releaseItem.getPipelineId());
        entity.setJobId(releaseItem.getJobId());
        entity.setJobName(releaseItem.getJobName());
        entity.setRef(releaseItem.getRef());
        entity.setSha(releaseItem.getSha());
        entity.setImageRepository(releaseItem.getImageRepository());
        entity.setImageTag(releaseItem.getImageTag());
        entity.setImageDigest(releaseItem.getImageDigest());
        entity.setImageRef(releaseItem.getImageRef());
        entity.setFallbackRef(releaseItem.getFallbackRef());
        entity.setBuiltAt(releaseItem.getBuiltAt());
        return entity;
    }

    public ReleaseItem toReleaseItem(ReleaseItemEntity entity) {
        return ReleaseItem.builder()
                .id(entity.getId())
                .releaseId(entity.getReleaseId())
                .serviceKey(entity.getServiceKey())
                .projectPath(entity.getProjectPath())
                .pipelineId(entity.getPipelineId())
                .jobId(entity.getJobId())
                .jobName(entity.getJobName())
                .ref(entity.getRef())
                .sha(entity.getSha())
                .imageRepository(entity.getImageRepository())
                .imageTag(entity.getImageTag())
                .imageDigest(entity.getImageDigest())
                .imageRef(entity.getImageRef())
                .fallbackRef(entity.getFallbackRef())
                .builtAt(entity.getBuiltAt())
                .build();
    }

    public DeploymentEntity toDeploymentEntity(Deployment deployment) {
        DeploymentEntity entity = new DeploymentEntity();
        entity.setId(deployment.getId());
        entity.setReleaseId(deployment.getReleaseId());
        entity.setPipelineId(deployment.getPipelineId());
        entity.setStatus(deployment.getStatus());
        entity.setFailureReason(deployment.getFailureReason());
        entity.setRequestedAt(deployment.getRequestedAt());
        entity.setStartedAt(deployment.getStartedAt());
        entity.setFinishedAt(deployment.getFinishedAt());
        entity.setUpdatedAt(deployment.getUpdatedAt());
        return entity;
    }

    public Deployment toDeployment(DeploymentEntity entity) {
        return Deployment.builder()
                .id(entity.getId())
                .releaseId(entity.getReleaseId())
                .pipelineId(entity.getPipelineId())
                .status(entity.getStatus())
                .failureReason(entity.getFailureReason())
                .requestedAt(entity.getRequestedAt())
                .startedAt(entity.getStartedAt())
                .finishedAt(entity.getFinishedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public FailedJobLogEntity toFailedJobLogEntity(FailedJobLog failedJobLog) {
        FailedJobLogEntity entity = new FailedJobLogEntity();
        entity.setId(failedJobLog.getId());
        entity.setDeploymentId(failedJobLog.getDeploymentId());
        entity.setPipelineId(failedJobLog.getPipelineId());
        entity.setJobId(failedJobLog.getJobId());
        entity.setJobName(failedJobLog.getJobName());
        entity.setStage(failedJobLog.getStage());
        entity.setStatus(failedJobLog.getStatus());
        entity.setAllowFailure(failedJobLog.isAllowFailure());
        entity.setJobWebUrl(failedJobLog.getJobWebUrl() != null ? failedJobLog.getJobWebUrl().toString() : null);
        entity.setStartedAt(failedJobLog.getStartedAt());
        entity.setFinishedAt(failedJobLog.getFinishedAt());
        entity.setTraceAvailable(failedJobLog.isTraceAvailable());
        entity.setTrace(failedJobLog.getTrace());
        entity.setTraceErrorMessage(failedJobLog.getTraceErrorMessage());
        entity.setCreatedAt(failedJobLog.getCreatedAt());
        return entity;
    }

    public FailedJobLog toFailedJobLog(FailedJobLogEntity entity) {
        return FailedJobLog.builder()
                .id(entity.getId())
                .deploymentId(entity.getDeploymentId())
                .pipelineId(entity.getPipelineId())
                .jobId(entity.getJobId())
                .jobName(entity.getJobName())
                .stage(entity.getStage())
                .status(entity.getStatus())
                .allowFailure(entity.isAllowFailure())
                .jobWebUrl(entity.getJobWebUrl() != null ? URI.create(entity.getJobWebUrl()) : null)
                .startedAt(entity.getStartedAt())
                .finishedAt(entity.getFinishedAt())
                .traceAvailable(entity.isTraceAvailable())
                .trace(entity.getTrace())
                .traceErrorMessage(entity.getTraceErrorMessage())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
