package org.nextples.releasemanagementservice.infrastructure.persistence.adapter;

import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseItem;
import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import org.nextples.releasemanagementservice.domain.port.ReleaseItemRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseRepositoryPort;
import org.nextples.releasemanagementservice.infrastructure.persistence.mapper.PersistenceMapper;
import org.nextples.releasemanagementservice.infrastructure.persistence.repository.DeploymentJpaRepository;
import org.nextples.releasemanagementservice.infrastructure.persistence.repository.ReleaseItemJpaRepository;
import org.nextples.releasemanagementservice.infrastructure.persistence.repository.ReleaseJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReleasePersistenceAdapter implements ReleaseRepositoryPort, ReleaseItemRepositoryPort {

    private final ReleaseJpaRepository releaseJpaRepository;
    private final ReleaseItemJpaRepository releaseItemJpaRepository;
    private final DeploymentJpaRepository deploymentJpaRepository;
    private final PersistenceMapper persistenceMapper;

    @Override
    public Release save(Release release) {
        return persistenceMapper.toRelease(
                releaseJpaRepository.save(persistenceMapper.toReleaseEntity(release)),
                release.getItems()
        );
    }

    @Override
    public Optional<Release> findById(UUID releaseId) {
        return releaseJpaRepository.findById(releaseId)
                .map(entity -> persistenceMapper.toRelease(entity, List.of()));
    }

    @Override
    public Optional<Release> findByReleaseVersion(String releaseVersion) {
        return releaseJpaRepository.findByReleaseVersion(releaseVersion)
                .map(entity -> persistenceMapper.toRelease(entity, List.of()));
    }

    @Override
    public List<Release> findAll(String environment, ReleaseStatus status, int limit) {
        PageRequest pageRequest = PageRequest.of(0, limit);
        if (environment != null && status != null) {
            return releaseJpaRepository.findByEnvironmentAndStatusOrderByCreatedAtDesc(environment, status, pageRequest)
                    .stream()
                    .map(entity -> persistenceMapper.toRelease(entity, List.of()))
                    .toList();
        }
        if (environment != null) {
            return releaseJpaRepository.findByEnvironmentOrderByCreatedAtDesc(environment, pageRequest).stream()
                    .map(entity -> persistenceMapper.toRelease(entity, List.of()))
                    .toList();
        }
        if (status != null) {
            return releaseJpaRepository.findByStatusOrderByCreatedAtDesc(status, pageRequest).stream()
                    .map(entity -> persistenceMapper.toRelease(entity, List.of()))
                    .toList();
        }
        return releaseJpaRepository.findAllByOrderByCreatedAtDesc(pageRequest).stream()
                .map(entity -> persistenceMapper.toRelease(entity, List.of()))
                .toList();
    }

    @Override
    public Optional<Release> findByDeploymentId(UUID deploymentId) {
        return deploymentJpaRepository.findById(deploymentId)
                .flatMap(deployment -> findById(deployment.getReleaseId()));
    }

    @Override
    public Optional<Release> findByPipelineId(long pipelineId) {
        return deploymentJpaRepository.findByPipelineId(pipelineId)
                .flatMap(deployment -> findById(deployment.getReleaseId()));
    }

    @Override
    public List<ReleaseItem> saveAll(List<ReleaseItem> releaseItems) {
        return releaseItemJpaRepository.saveAll(releaseItems.stream().map(persistenceMapper::toReleaseItemEntity).toList())
                .stream()
                .map(persistenceMapper::toReleaseItem)
                .toList();
    }

    @Override
    public List<ReleaseItem> findByReleaseId(UUID releaseId) {
        return releaseItemJpaRepository.findByReleaseIdOrderByServiceKeyAsc(releaseId).stream()
                .map(persistenceMapper::toReleaseItem)
                .toList();
    }
}
