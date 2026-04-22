package org.nextples.releasemanagementservice.application.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.nextples.releasemanagementservice.domain.exception.ReleaseNotFoundException;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseRepositoryPort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetReleaseStatusByVersionService {

    private final ReleaseRepositoryPort releaseRepositoryPort;
    private final DeploymentRepositoryPort deploymentRepositoryPort;
    private final FailedJobLogService failedJobLogService;
    private final RefreshDeploymentService refreshDeploymentService;

    public ReleaseStatusSnapshot get(String releaseVersion) {
        Release release = releaseRepositoryPort.findByReleaseVersion(releaseVersion)
                .orElseThrow(() -> ReleaseNotFoundException.byVersion(releaseVersion));
        return buildSnapshot(release, false, releaseVersion);
    }

    public ReleaseStatusSnapshot getByPipelineId(long pipelineId) {
        Release release = releaseRepositoryPort.findByPipelineId(pipelineId)
                .orElseThrow(() -> ReleaseNotFoundException.byPipelineId(pipelineId));
        return buildSnapshot(release, true, String.valueOf(pipelineId));
    }

    private ReleaseStatusSnapshot buildSnapshot(Release release, boolean pipelineLookup, String lookupValue) {
        Deployment deployment = deploymentRepositoryPort.findByReleaseId(release.getId()).orElse(null);

        if (shouldRefresh(deployment)) {
            refreshDeploymentService.refresh(deployment.getId());
            release = releaseRepositoryPort.findById(release.getId())
                    .orElseThrow(() -> releaseNotFound(pipelineLookup, lookupValue));
            deployment = deploymentRepositoryPort.findByReleaseId(release.getId()).orElse(null);
        }

        List<FailedJobLog> failedJobLogs = failedJobLogService.getByReleaseId(release.getId());
        if (shouldBackfillFailureLogs(deployment, failedJobLogs)) {
            refreshDeploymentService.refresh(deployment.getId());
            release = releaseRepositoryPort.findById(release.getId())
                    .orElseThrow(() -> releaseNotFound(pipelineLookup, lookupValue));
            deployment = deploymentRepositoryPort.findByReleaseId(release.getId()).orElse(null);
            failedJobLogs = failedJobLogService.getByReleaseId(release.getId());
        }

        return ReleaseStatusSnapshot.builder()
                .release(release)
                .deployment(deployment)
                .failedJobLogs(failedJobLogs)
                .build();
    }

    private boolean shouldRefresh(Deployment deployment) {
        if (deployment == null) {
            return false;
        }
        return deployment.getStatus() == DeploymentStatus.REQUESTED || deployment.getStatus() == DeploymentStatus.IN_PROGRESS;
    }

    private boolean shouldBackfillFailureLogs(Deployment deployment, List<FailedJobLog> failedJobLogs) {
        return deployment != null
                && deployment.getStatus() == DeploymentStatus.FAILED
                && (failedJobLogs == null || failedJobLogs.isEmpty());
    }

    private ReleaseNotFoundException releaseNotFound(boolean pipelineLookup, String lookupValue) {
        return pipelineLookup
                ? ReleaseNotFoundException.byPipelineId(Long.parseLong(lookupValue))
                : ReleaseNotFoundException.byVersion(lookupValue);
    }
}
