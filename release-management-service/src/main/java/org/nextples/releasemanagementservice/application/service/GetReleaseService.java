package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.exception.ReleaseNotFoundException;
import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import org.nextples.releasemanagementservice.domain.port.ReleaseItemRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseRepositoryPort;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetReleaseService {

    private final ReleaseRepositoryPort releaseRepositoryPort;
    private final ReleaseItemRepositoryPort releaseItemRepositoryPort;

    public Release getById(UUID releaseId) {
        Release release = releaseRepositoryPort.findById(releaseId)
                .orElseThrow(() -> new ReleaseNotFoundException(releaseId.toString()));
        return release.toBuilder()
                .items(releaseItemRepositoryPort.findByReleaseId(releaseId))
                .build();
    }

    public List<Release> getAll(String environment, String status, int limit) {
        ReleaseStatus releaseStatus = status != null ? ReleaseStatus.valueOf(status) : null;
        return releaseRepositoryPort.findAll(environment, releaseStatus, limit).stream()
                .map(release -> release.toBuilder()
                        .items(releaseItemRepositoryPort.findByReleaseId(release.getId()))
                        .build())
                .toList();
    }
}
