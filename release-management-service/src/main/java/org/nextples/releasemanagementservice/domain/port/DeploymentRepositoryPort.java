package org.nextples.releasemanagementservice.domain.port;

import java.util.List;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface DeploymentRepositoryPort {

    Deployment save(Deployment deployment);

    Optional<Deployment> findByReleaseId(UUID releaseId);

    Optional<Deployment> findById(UUID deploymentId);

    Optional<Deployment> findByPipelineId(long pipelineId);

    List<Deployment> findByStatuses(Set<DeploymentStatus> statuses, int limit);
}
