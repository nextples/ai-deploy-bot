package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.exception.DeploymentNotFoundException;
import org.nextples.releasemanagementservice.domain.exception.ReleaseNotFoundException;
import org.nextples.releasemanagementservice.domain.model.ActorContext;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseFailureReason;
import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.GitLabIntegrationPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class RefreshDeploymentService {

    private static final Set<String> IN_PROGRESS_STATUSES = Set.of(
            "created",
            "pending",
            "running",
            "preparing",
            "waiting_for_resource"
    );

    private final DeploymentRepositoryPort deploymentRepositoryPort;
    private final ReleaseRepositoryPort releaseRepositoryPort;
    private final GitLabIntegrationPort gitLabIntegrationPort;
    private final FailedJobLogService failedJobLogService;
    private final Clock clock;

    @Transactional
    public ReleaseAggregate refresh(UUID deploymentId) {
        Deployment deployment = deploymentRepositoryPort.findById(deploymentId)
                .orElseThrow(() -> new DeploymentNotFoundException(deploymentId.toString()));
        Release release = releaseRepositoryPort.findById(deployment.getReleaseId())
                .orElseThrow(() -> new ReleaseNotFoundException(deployment.getReleaseId().toString()));

        Instant now = Instant.now(clock);
        ActorContext actorContext = buildActorContext(release.getActorTelegramUserId());
        var pipelineState = gitLabIntegrationPort.getPipeline(deployment.getPipelineId(), actorContext);
        String status = pipelineState.getStatus() != null ? pipelineState.getStatus().toLowerCase() : "";

        Deployment updatedDeployment;
        Release updatedRelease;

        if (IN_PROGRESS_STATUSES.contains(status)) {
            updatedDeployment = deploymentRepositoryPort.save(deployment.toBuilder()
                    .status(DeploymentStatus.IN_PROGRESS)
                    .startedAt(firstNonNull(deployment.getStartedAt(), pipelineState.getCreatedAt(), now))
                    .updatedAt(now)
                    .build());
            updatedRelease = releaseRepositoryPort.save(release.toBuilder()
                    .status(ReleaseStatus.DEPLOY_IN_PROGRESS)
                    .updatedAt(now)
                    .build());
        } else if ("success".equals(status) || "succeeded".equals(status)) {
            updatedDeployment = deploymentRepositoryPort.save(deployment.toBuilder()
                    .status(DeploymentStatus.SUCCEEDED)
                    .startedAt(firstNonNull(deployment.getStartedAt(), pipelineState.getCreatedAt(), now))
                    .finishedAt(firstNonNull(pipelineState.getFinishedAt(), now))
                    .updatedAt(now)
                    .build());
            updatedRelease = releaseRepositoryPort.save(release.toBuilder()
                    .status(ReleaseStatus.DEPLOYED)
                    .updatedAt(now)
                    .build());
        } else if ("failed".equals(status)) {
            failedJobLogService.replace(
                    deployment.getId(),
                    deployment.getPipelineId(),
                    gitLabIntegrationPort.getPipelineFailureLogs(deployment.getPipelineId(), actorContext)
            );
            updatedDeployment = deploymentRepositoryPort.save(deployment.toBuilder()
                    .status(DeploymentStatus.FAILED)
                    .failureReason(ReleaseFailureReason.DEPLOY_FAILED)
                    .startedAt(firstNonNull(deployment.getStartedAt(), pipelineState.getCreatedAt(), now))
                    .finishedAt(firstNonNull(pipelineState.getFinishedAt(), now))
                    .updatedAt(now)
                    .build());
            updatedRelease = releaseRepositoryPort.save(release.toBuilder()
                    .status(ReleaseStatus.INVALID)
                    .failureReason(ReleaseFailureReason.DEPLOY_FAILED)
                    .updatedAt(now)
                    .build());
        } else {
            updatedDeployment = deploymentRepositoryPort.save(deployment.toBuilder()
                    .status(DeploymentStatus.FAILED)
                    .failureReason(ReleaseFailureReason.DEPLOY_FAILED)
                    .startedAt(firstNonNull(deployment.getStartedAt(), pipelineState.getCreatedAt(), now))
                    .finishedAt(firstNonNull(pipelineState.getFinishedAt(), now))
                    .updatedAt(now)
                    .build());
            updatedRelease = releaseRepositoryPort.save(release.toBuilder()
                    .status(ReleaseStatus.FAILED)
                    .failureReason(ReleaseFailureReason.DEPLOY_FAILED)
                    .updatedAt(now)
                    .build());
        }

        return ReleaseAggregate.builder()
                .release(updatedRelease)
                .deployment(updatedDeployment)
                .build();
    }

    private Instant firstNonNull(Instant... values) {
        for (Instant value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private ActorContext buildActorContext(String actorTelegramUserId) {
        return StringUtils.hasText(actorTelegramUserId) ? ActorContext.user(actorTelegramUserId) : ActorContext.system();
    }
}
