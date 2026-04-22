package org.nextples.releasemanagementservice.infrastructure.persistence.repository;

import java.util.Collection;
import java.util.List;
import org.nextples.releasemanagementservice.infrastructure.persistence.entity.DeploymentEntity;
import java.util.Optional;
import java.util.UUID;
import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeploymentJpaRepository extends JpaRepository<DeploymentEntity, UUID> {

    Optional<DeploymentEntity> findByReleaseId(UUID releaseId);

    Optional<DeploymentEntity> findByPipelineId(Long pipelineId);

    List<DeploymentEntity> findByStatusInOrderByRequestedAtAsc(Collection<DeploymentStatus> statuses, Pageable pageable);
}
