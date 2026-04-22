package org.nextples.intentprocessor.service.pipeline.middleware;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.config.IntentProcessorProperties;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.dto.ProcessingStatus;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseCommand;
import org.nextples.intentprocessor.support.TestDataFactory;

class ConfidenceMiddlewareTest {

    @Test
    void shouldRejectCommandWhenConfidenceBelowThreshold() {
        IntentProcessorProperties properties = new IntentProcessorProperties();
        properties.setConfidenceThreshold(0.8d);
        ConfidenceMiddleware middleware = new ConfidenceMiddleware(properties);

        InitiateReleaseCommand command = TestDataFactory.releaseCommand();
        command.setConfidence(0.4d);

        ProcessingResponse response = middleware.invoke(
                command,
                () -> ProcessingResponse.executed(command.getCommandType(), command.getCorrelationId(), "ok", null)
        );

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.REJECTED);
        assertThat(response.getMessage()).contains("уверенно распознать");
    }
}
