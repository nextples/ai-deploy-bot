package org.nextples.releasemanagementservice.domain.port;

import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import java.util.List;
import java.util.UUID;

public interface FailedJobLogRepositoryPort {

    List<FailedJobLog> replace(UUID deploymentId, List<FailedJobLog> failedJobLogs);

    List<FailedJobLog> findByReleaseId(UUID releaseId);
}
