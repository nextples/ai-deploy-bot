package org.nextples.intentprocessor.service.pipeline.commands.release;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.dto.ProcessingStatus;
import org.nextples.intentprocessor.integration.releasemanagement.ReleaseManagementServiceClient;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientOutcome;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusClientResult;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusManagementResponse;
import org.nextples.intentprocessor.service.llm.ReleaseFailureAnalysisService;
import org.nextples.intentprocessor.support.TestDataFactory;

class GetReleaseStatusHandlerTest {

    @Test
    void shouldReturnFailureAnalysisForFailedRelease() {
        ReleaseManagementServiceClient client = mock(ReleaseManagementServiceClient.class);
        ReleaseFailureAnalysisService analysisService = mock(ReleaseFailureAnalysisService.class);
        GetReleaseStatusHandler handler = new GetReleaseStatusHandler(client, analysisService);
        GetReleaseStatusCommand command = TestDataFactory.releaseStatusCommand();
        ReleaseStatusManagementResponse statusResponse = TestDataFactory.failedReleaseStatusResponse();

        when(client.getReleaseStatus(command)).thenReturn(ReleaseStatusClientResult.builder()
                .outcome(ReleaseManagementClientOutcome.SUCCESS)
                .releaseStatus(statusResponse)
                .payload(Map.of("releaseId", statusResponse.getReleaseId()))
                .build());
        when(analysisService.analyze(statusResponse)).thenReturn(
                ReleaseFailureAnalysisService.FailureAnalysis.heuristic("Не удалось найти нужный образ frontend.")
        );

        ProcessingResponse response = handler.handle(command);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.SUCCESS);
        assertThat(response.getMessage()).contains("Возможная причина");
        assertThat(response.getMetadata()).containsEntry("releaseVersion", "2026.04.20_003");
        assertThat(response.getMetadata()).containsEntry("pipelineId", 2118L);
    }

    @Test
    void shouldReturnFriendlyFailureResponseWhenStatusLookupFails() {
        ReleaseManagementServiceClient client = mock(ReleaseManagementServiceClient.class);
        ReleaseFailureAnalysisService analysisService = mock(ReleaseFailureAnalysisService.class);
        GetReleaseStatusHandler handler = new GetReleaseStatusHandler(client, analysisService);
        GetReleaseStatusCommand command = TestDataFactory.releaseStatusCommand();

        when(client.getReleaseStatus(command)).thenReturn(ReleaseStatusClientResult.builder()
                .outcome(ReleaseManagementClientOutcome.FAILURE)
                .message("Не нашел такой релиз. Проверьте номер релиза или укажите pipeline.")
                .payload(Map.of("errorCode", "RELEASE_NOT_FOUND"))
                .build());

        ProcessingResponse response = handler.handle(command);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(response.getMessage()).contains("Не нашел такой релиз");
        assertThat(response.getMetadata()).containsEntry("errorCode", "RELEASE_NOT_FOUND");
    }
}
