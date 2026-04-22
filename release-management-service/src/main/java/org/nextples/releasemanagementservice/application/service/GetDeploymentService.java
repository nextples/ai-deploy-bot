package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.exception.ReleaseNotFoundException;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseRepositoryPort;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetDeploymentService {

    private final ReleaseRepositoryPort releaseRepositoryPort;
    private final DeploymentRepositoryPort deploymentRepositoryPort;

    public Deployment getByReleaseId(UUID releaseId) {
        releaseRepositoryPort.findById(releaseId)
                .orElseThrow(() -> new ReleaseNotFoundException(releaseId.toString()));
        return deploymentRepositoryPort.findByReleaseId(releaseId).orElse(null);
    }
}
