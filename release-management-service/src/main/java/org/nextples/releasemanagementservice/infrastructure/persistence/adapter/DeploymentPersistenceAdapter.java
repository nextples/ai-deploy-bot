package org.nextples.releasemanagementservice.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Set;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import org.nextples.releasemanagementservice.infrastructure.persistence.mapper.PersistenceMapper;
import org.nextples.releasemanagementservice.infrastructure.persistence.repository.DeploymentJpaRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeploymentPersistenceAdapter implements DeploymentRepositoryPort {

    private final DeploymentJpaRepository deploymentJpaRepository;
    private final PersistenceMapper persistenceMapper;

    @Override
    public Deployment save(Deployment deployment) {
        return persistenceMapper.toDeployment(
                deploymentJpaRepository.save(persistenceMapper.toDeploymentEntity(deployment))
        );
    }

    @Override
    public Optional<Deployment> findByReleaseId(UUID releaseId) {
        return deploymentJpaRepository.findByReleaseId(releaseId).map(persistenceMapper::toDeployment);
    }

    @Override
    public Optional<Deployment> findById(UUID deploymentId) {
        return deploymentJpaRepository.findById(deploymentId).map(persistenceMapper::toDeployment);
    }

    @Override
    public Optional<Deployment> findByPipelineId(long pipelineId) {
        return deploymentJpaRepository.findByPipelineId(pipelineId).map(persistenceMapper::toDeployment);
    }

    @Override
    public List<Deployment> findByStatuses(Set<DeploymentStatus> statuses, int limit) {
        return deploymentJpaRepository.findByStatusInOrderByRequestedAtAsc(statuses, PageRequest.of(0, limit)).stream()
                .map(persistenceMapper::toDeployment)
                .toList();
    }
}
