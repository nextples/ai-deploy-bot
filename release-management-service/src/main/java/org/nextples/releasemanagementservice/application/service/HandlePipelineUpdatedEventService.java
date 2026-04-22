package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.model.PipelineUpdatedEvent;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HandlePipelineUpdatedEventService {

    private final DeploymentRepositoryPort deploymentRepositoryPort;
    private final RefreshDeploymentService refreshDeploymentService;

    @Transactional
    public Optional<ReleaseAggregate> handle(PipelineUpdatedEvent event) {
        return deploymentRepositoryPort.findByPipelineId(event.getPipelineId())
                .map(deployment -> refreshDeploymentService.refresh(deployment.getId()));
    }
}
