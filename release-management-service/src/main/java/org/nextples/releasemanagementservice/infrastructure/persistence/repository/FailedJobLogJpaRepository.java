package org.nextples.releasemanagementservice.infrastructure.persistence.repository;

import org.nextples.releasemanagementservice.infrastructure.persistence.entity.FailedJobLogEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface FailedJobLogJpaRepository extends JpaRepository<FailedJobLogEntity, UUID> {

    @Modifying
    void deleteByDeploymentId(UUID deploymentId);

    @Query("""
            select log
            from FailedJobLogEntity log
            join DeploymentEntity deployment on deployment.id = log.deploymentId
            where deployment.releaseId = :releaseId
            order by log.createdAt desc, log.jobId asc
            """)
    List<FailedJobLogEntity> findByReleaseId(UUID releaseId);
}
