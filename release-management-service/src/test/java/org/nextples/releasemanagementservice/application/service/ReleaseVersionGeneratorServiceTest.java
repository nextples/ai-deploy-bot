package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.port.ReleaseVersionCounterPort;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReleaseVersionGeneratorServiceTest {

    @Test
    void shouldGenerateHumanReadableReleaseVersion() {
        ReleaseVersionCounterPort counterPort = mock(ReleaseVersionCounterPort.class);
        when(counterPort.nextSequence(java.time.LocalDate.of(2026, 4, 13))).thenReturn(7);
        Clock clock = Clock.fixed(Instant.parse("2026-04-13T11:00:00Z"), ZoneOffset.UTC);

        ReleaseVersionGeneratorService service = new ReleaseVersionGeneratorService(counterPort, clock);

        assertThat(service.generate()).isEqualTo("2026.04.13_007");
    }
}
