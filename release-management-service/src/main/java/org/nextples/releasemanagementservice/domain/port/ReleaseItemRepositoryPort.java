package org.nextples.releasemanagementservice.domain.port;

import org.nextples.releasemanagementservice.domain.model.ReleaseItem;
import java.util.List;
import java.util.UUID;

public interface ReleaseItemRepositoryPort {

    List<ReleaseItem> saveAll(List<ReleaseItem> releaseItems);

    List<ReleaseItem> findByReleaseId(UUID releaseId);
}
