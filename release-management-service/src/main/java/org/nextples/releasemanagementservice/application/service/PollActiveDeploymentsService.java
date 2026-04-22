package org.nextples.releasemanagementservice.application.service;

import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PollActiveDeploymentsService {

    private static final Set<DeploymentStatus> ACTIVE_STATUSES = Set.of(
            DeploymentStatus.REQUESTED,
            DeploymentStatus.IN_PROGRESS
    );

    private final DeploymentRepositoryPort deploymentRepositoryPort;
    private final RefreshDeploymentService refreshDeploymentService;

    public void poll(int batchSize) {
        List<Deployment> deployments = deploymentRepositoryPort.findByStatuses(ACTIVE_STATUSES, batchSize);
        for (Deployment deployment : deployments) {
            try {
                refreshDeploymentService.refresh(deployment.getId());
            } catch (RuntimeException exception) {
                log.error("Failed to refresh deploymentId={} during polling", deployment.getId(), exception);
            }
        }
    }
}
