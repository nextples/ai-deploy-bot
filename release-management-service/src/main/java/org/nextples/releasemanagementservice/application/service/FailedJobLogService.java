package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.port.FailedJobLogRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FailedJobLogService {

    private final FailedJobLogRepositoryPort failedJobLogRepositoryPort;
    private final Clock clock;

    public List<FailedJobLog> replace(UUID deploymentId, long pipelineId, List<FailedJobLog> failedJobLogs) {
        Instant createdAt = Instant.now(clock);
        List<FailedJobLog> logsToSave = failedJobLogs.stream()
                .map(log -> log.toBuilder()
                        .id(log.getId() != null ? log.getId() : UUID.randomUUID())
                        .deploymentId(deploymentId)
                        .pipelineId(pipelineId)
                        .createdAt(createdAt)
                        .build())
                .toList();
        return failedJobLogRepositoryPort.replace(deploymentId, logsToSave);
    }

    public List<FailedJobLog> getByReleaseId(UUID releaseId) {
        return failedJobLogRepositoryPort.findByReleaseId(releaseId);
    }
}
