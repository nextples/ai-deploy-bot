package org.nextples.intentprocessor.service.pipeline.middleware;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.dto.ProcessingStatus;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseCommand;
import org.nextples.intentprocessor.support.TestDataFactory;

class ValidationMiddlewareTest {

    @Test
    void shouldRejectCommandWhenRequiredArgumentIsMissing() {
        ValidationMiddleware middleware = new ValidationMiddleware(
                Validation.buildDefaultValidatorFactory().getValidator()
        );
        InitiateReleaseCommand command = TestDataFactory.releaseCommand();
        command.setTargetEnvironment(null);

        ProcessingResponse response = middleware.invoke(
                command,
                () -> ProcessingResponse.executed(command.getCommandType(), command.getCorrelationId(), "ok", null)
        );

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.REJECTED);
        assertThat(response.getMessage()).contains("targetEnvironment");
    }
}
