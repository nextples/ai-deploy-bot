package org.nextples.releasemanagementservice.domain.port;

import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReleaseRepositoryPort {

    Release save(Release release);

    Optional<Release> findById(UUID releaseId);

    Optional<Release> findByReleaseVersion(String releaseVersion);

    List<Release> findAll(String environment, ReleaseStatus status, int limit);

    Optional<Release> findByDeploymentId(UUID deploymentId);

    Optional<Release> findByPipelineId(long pipelineId);
}
