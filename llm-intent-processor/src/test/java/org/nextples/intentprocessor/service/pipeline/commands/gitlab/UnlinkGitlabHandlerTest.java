package org.nextples.intentprocessor.service.pipeline.commands.gitlab;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.dto.ProcessingStatus;
import org.nextples.intentprocessor.integration.gitlabauth.GitlabAuthServiceClient;
import org.nextples.intentprocessor.integration.gitlabauth.GitlabAuthServiceClientException;
import org.nextples.intentprocessor.integration.gitlabauth.dto.GitlabAuthClientResult;
import org.nextples.intentprocessor.model.SupportedIntent;

class UnlinkGitlabHandlerTest {

    @Test
    void shouldReturnSuccessWhenAccountUnlinked() {
        GitlabAuthServiceClient client = mock(GitlabAuthServiceClient.class);
        UnlinkGitlabHandler handler = new UnlinkGitlabHandler(client);
        UnlinkGitlabCommand command = command();

        when(client.unlink(command.getTelegramUserId(), command.getCorrelationId())).thenReturn(
                GitlabAuthClientResult.builder()
                        .message("GitLab-аккаунт отвязан.")
                        .metadata(Map.of("linkStatus", "UNLINKED"))
                        .build()
        );

        ProcessingResponse response = handler.handle(command);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.SUCCESS);
        assertThat(response.getMessage()).isEqualTo("GitLab-аккаунт отвязан.");
        assertThat(response.getMetadata()).containsEntry("linkStatus", "UNLINKED");
    }

    @Test
    void shouldReturnSuccessWhenAccountAlreadyUnlinked() {
        GitlabAuthServiceClient client = mock(GitlabAuthServiceClient.class);
        UnlinkGitlabHandler handler = new UnlinkGitlabHandler(client);
        UnlinkGitlabCommand command = command();

        when(client.unlink(command.getTelegramUserId(), command.getCorrelationId())).thenThrow(
                new GitlabAuthServiceClientException(
                        "not linked",
                        null,
                        Map.of("httpStatus", 404, "errorCode", "NOT_LINKED")
                )
        );

        ProcessingResponse response = handler.handle(command);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.SUCCESS);
        assertThat(response.getMessage()).isEqualTo("GitLab-аккаунт уже не привязан.");
        assertThat(response.getMetadata()).containsEntry("linkStatus", "UNLINKED");
    }

    @Test
    void shouldReturnFriendlyFailureWhenAuthClientThrowsTransportError() {
        GitlabAuthServiceClient client = mock(GitlabAuthServiceClient.class);
        UnlinkGitlabHandler handler = new UnlinkGitlabHandler(client);
        UnlinkGitlabCommand command = command();

        when(client.unlink(command.getTelegramUserId(), command.getCorrelationId())).thenThrow(
                new GitlabAuthServiceClientException(
                        "boom",
                        new RuntimeException("connect timeout"),
                        Map.of("reason", "connect timeout")
                )
        );

        ProcessingResponse response = handler.handle(command);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(response.getMessage()).isEqualTo("Сейчас не получается отвязать GitLab. Попробуйте чуть позже.");
        assertThat(response.getMetadata()).containsEntry("reason", "connect timeout");
    }

    private UnlinkGitlabCommand command() {
        UnlinkGitlabCommand command = new UnlinkGitlabCommand();
        command.setIntent(SupportedIntent.UNLINK_GITLAB);
        command.setTelegramUserId("123456");
        command.setChatId("chat-1");
        command.setMessageId("message-1");
        command.setOriginalText("/unlink_gitlab");
        command.setCorrelationId("corr-123");
        command.setTimestamp(Instant.parse("2026-04-15T12:00:00Z"));
        command.setConfidence(0.99d);
        return command;
    }
}
