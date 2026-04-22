package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.model.ServiceKey;
import org.nextples.releasemanagementservice.support.TestDataFactory;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReleaseFingerprintServiceTest {

    private final ReleaseFingerprintService service = new ReleaseFingerprintService();

    @Test
    void shouldGenerateDeterministicFingerprintFromSortedItems() {
        String fingerprint = service.generate(List.of(
                TestDataFactory.releaseItem(ServiceKey.NEURAL, "registry/neural@sha256:333"),
                TestDataFactory.releaseItem(ServiceKey.BACKEND, "registry/backend@sha256:111"),
                TestDataFactory.releaseItem(ServiceKey.FRONTEND, "registry/frontend@sha256:222")
        ));

        assertThat(fingerprint).isEqualTo("c61a31fed6ab70ee0c420ec04d14835dd8138008208c581097a5f354790f9ef6");
    }
}
