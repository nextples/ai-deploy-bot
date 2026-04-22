package org.nextples.releasemanagementservice.infrastructure.polling;

import lombok.RequiredArgsConstructor;
import org.nextples.releasemanagementservice.application.service.PollActiveDeploymentsService;
import org.nextples.releasemanagementservice.config.ReleaseManagementProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "release.polling", name = "enabled", havingValue = "true")
public class ActiveDeploymentPollingScheduler {

    private final ReleaseManagementProperties properties;
    private final PollActiveDeploymentsService pollActiveDeploymentsService;

    @Scheduled(
            initialDelayString = "${release.polling.initial-delay-ms:5000}",
            fixedDelayString = "${release.polling.fixed-delay-ms:10000}"
    )
    public void poll() {
        pollActiveDeploymentsService.poll(properties.getPolling().getBatchSize());
    }
}
