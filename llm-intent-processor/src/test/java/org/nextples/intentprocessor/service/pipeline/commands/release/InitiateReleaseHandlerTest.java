package org.nextples.intentprocessor.service.pipeline.commands.release;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.dto.ProcessingStatus;
import org.nextples.intentprocessor.integration.releasemanagement.ReleaseManagementClientException;
import org.nextples.intentprocessor.integration.releasemanagement.ReleaseManagementServiceClient;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientOutcome;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientResult;
import org.nextples.intentprocessor.support.TestDataFactory;

class InitiateReleaseHandlerTest {

    @Test
    void shouldReturnExecutedResponseWhenDownstreamSucceeded() {
        ReleaseManagementServiceClient client = mock(ReleaseManagementServiceClient.class);
        InitiateReleaseHandler handler = new InitiateReleaseHandler(client);
        InitiateReleaseCommand command = TestDataFactory.releaseCommand();

        when(client.initiateRelease(command)).thenReturn(ReleaseManagementClientResult.builder()
                .outcome(ReleaseManagementClientOutcome.SUCCESS)
                .message("Релиз успешно запущен.")
                .payload(Map.of("releaseId", "rel-1"))
                .build());

        ProcessingResponse response = handler.handle(command);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.SUCCESS);
        assertThat(response.getMetadata()).containsEntry("releaseId", "rel-1");
    }

    @Test
    void shouldReturnFriendlyFailureResponseWhenClientThrowsTransportError() {
        ReleaseManagementServiceClient client = mock(ReleaseManagementServiceClient.class);
        InitiateReleaseHandler handler = new InitiateReleaseHandler(client);
        InitiateReleaseCommand command = TestDataFactory.releaseCommand();

        when(client.initiateRelease(command)).thenThrow(new ReleaseManagementClientException(
                "boom",
                new RuntimeException("connect timeout"),
                Map.of("reason", "connect timeout")
        ));

        ProcessingResponse response = handler.handle(command);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(response.getMessage()).isEqualTo("Не удалось запустить релиз. Попробуйте чуть позже.");
        assertThat(response.getMetadata()).containsEntry("reason", "connect timeout");
    }
}
