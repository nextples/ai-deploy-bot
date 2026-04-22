package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.port.FailedJobLogRepositoryPort;
import org.nextples.releasemanagementservice.support.TestDataFactory;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FailedJobLogServiceTest {

    @Test
    void shouldEnrichAndPersistFailedJobLogs() {
        InMemoryFailedJobLogRepository repository = new InMemoryFailedJobLogRepository();
        FailedJobLogService service = new FailedJobLogService(
                repository,
                Clock.fixed(Instant.parse("2026-04-13T12:00:00Z"), ZoneOffset.UTC)
        );
        UUID deploymentId = UUID.randomUUID();

        List<FailedJobLog> savedLogs = service.replace(deploymentId, 777L, List.of(TestDataFactory.failedJobLog(1L)));

        assertThat(savedLogs).hasSize(1);
        assertThat(savedLogs.getFirst().getDeploymentId()).isEqualTo(deploymentId);
        assertThat(savedLogs.getFirst().getPipelineId()).isEqualTo(777L);
        assertThat(savedLogs.getFirst().getCreatedAt()).isEqualTo(Instant.parse("2026-04-13T12:00:00Z"));
        assertThat(savedLogs.getFirst().getId()).isNotNull();
        assertThat(repository.savedLogs).hasSize(1);
    }

    private static final class InMemoryFailedJobLogRepository implements FailedJobLogRepositoryPort {
        private List<FailedJobLog> savedLogs = List.of();

        @Override
        public List<FailedJobLog> replace(UUID deploymentId, List<FailedJobLog> failedJobLogs) {
            this.savedLogs = failedJobLogs;
            return failedJobLogs;
        }

        @Override
        public List<FailedJobLog> findByReleaseId(UUID releaseId) {
            return savedLogs;
        }
    }
}
