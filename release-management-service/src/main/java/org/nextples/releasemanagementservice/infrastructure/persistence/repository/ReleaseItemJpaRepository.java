package org.nextples.releasemanagementservice.infrastructure.persistence.repository;

import org.nextples.releasemanagementservice.infrastructure.persistence.entity.ReleaseItemEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReleaseItemJpaRepository extends JpaRepository<ReleaseItemEntity, UUID> {

    List<ReleaseItemEntity> findByReleaseIdOrderByServiceKeyAsc(UUID releaseId);
}
