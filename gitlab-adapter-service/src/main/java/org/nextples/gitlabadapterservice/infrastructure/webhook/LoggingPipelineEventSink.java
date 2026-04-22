package org.nextples.gitlabadapterservice.infrastructure.webhook;

import org.nextples.gitlabadapterservice.domain.model.PipelineEvent;
import org.nextples.gitlabadapterservice.domain.port.PipelineEventSinkPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LoggingPipelineEventSink implements PipelineEventSinkPort {

    @Override
    public void accept(PipelineEvent event) {
        log.info(
                "Normalized pipeline webhook event received: eventType={}, projectId={}, pipelineId={}, status={}, ref={}, sha={}",
                event.getEventType(),
                event.getProjectId(),
                event.getPipelineId(),
                event.getStatus(),
                event.getRef(),
                event.getSha()
        );
    }
}
