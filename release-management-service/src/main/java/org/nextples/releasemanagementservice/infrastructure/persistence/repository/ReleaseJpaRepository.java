package org.nextples.releasemanagementservice.infrastructure.persistence.repository;

import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import org.nextples.releasemanagementservice.infrastructure.persistence.entity.ReleaseEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReleaseJpaRepository extends JpaRepository<ReleaseEntity, UUID> {

    Optional<ReleaseEntity> findByReleaseVersion(String releaseVersion);

    List<ReleaseEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<ReleaseEntity> findByEnvironmentOrderByCreatedAtDesc(String environment, Pageable pageable);

    List<ReleaseEntity> findByStatusOrderByCreatedAtDesc(ReleaseStatus status, Pageable pageable);

    List<ReleaseEntity> findByEnvironmentAndStatusOrderByCreatedAtDesc(String environment, ReleaseStatus status, Pageable pageable);
}
