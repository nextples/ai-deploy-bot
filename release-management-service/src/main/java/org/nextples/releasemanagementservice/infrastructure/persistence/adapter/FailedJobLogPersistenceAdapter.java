package org.nextples.releasemanagementservice.infrastructure.persistence.adapter;

import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.port.FailedJobLogRepositoryPort;
import org.nextples.releasemanagementservice.infrastructure.persistence.mapper.PersistenceMapper;
import org.nextples.releasemanagementservice.infrastructure.persistence.repository.FailedJobLogJpaRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class FailedJobLogPersistenceAdapter implements FailedJobLogRepositoryPort {

    private final FailedJobLogJpaRepository failedJobLogJpaRepository;
    private final PersistenceMapper persistenceMapper;

    @Override
    @Transactional
    public List<FailedJobLog> replace(UUID deploymentId, List<FailedJobLog> failedJobLogs) {
        failedJobLogJpaRepository.deleteByDeploymentId(deploymentId);
        return failedJobLogJpaRepository.saveAll(failedJobLogs.stream().map(persistenceMapper::toFailedJobLogEntity).toList())
                .stream()
                .map(persistenceMapper::toFailedJobLog)
                .toList();
    }

    @Override
    public List<FailedJobLog> findByReleaseId(UUID releaseId) {
        return failedJobLogJpaRepository.findByReleaseId(releaseId).stream()
                .map(persistenceMapper::toFailedJobLog)
                .toList();
    }
}
