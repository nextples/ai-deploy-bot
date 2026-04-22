package org.nextples.intentprocessor.service.pipeline.middleware;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.dto.ProcessingStatus;
import org.nextples.intentprocessor.service.pipeline.commands.release.GetReleaseStatusCommand;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseCommand;
import org.nextples.intentprocessor.support.TestDataFactory;

class ValidationMiddlewareTest {

    @Test
    void shouldReturnFriendlyMessageWhenReleaseEnvironmentIsMissing() {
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
        assertThat(response.getMessage()).contains("в какое окружение");
    }

    @Test
    void shouldReturnFriendlyMessageWhenReleaseStatusReferenceIsMissing() {
        ValidationMiddleware middleware = new ValidationMiddleware(
                Validation.buildDefaultValidatorFactory().getValidator()
        );
        GetReleaseStatusCommand command = TestDataFactory.releaseStatusCommand();
        command.setReleaseVersion(null);
        command.setPipelineId(null);

        ProcessingResponse response = middleware.invoke(
                command,
                () -> ProcessingResponse.executed(command.getCommandType(), command.getCorrelationId(), "ok", null)
        );

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.REJECTED);
        assertThat(response.getMessage()).contains("для какого релиза");
    }
}
