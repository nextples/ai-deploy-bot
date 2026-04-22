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

class LinkGitlabHandlerTest {

    @Test
    void shouldReturnUserActionRequiredWithUrlWhenLinkCreated() {
        GitlabAuthServiceClient client = mock(GitlabAuthServiceClient.class);
        LinkGitlabHandler handler = new LinkGitlabHandler(client);
        LinkGitlabCommand command = command();

        when(client.createLink(command.getTelegramUserId(), command.getCorrelationId())).thenReturn(
                GitlabAuthClientResult.builder()
                        .message("Откройте ссылку для привязки GitLab.")
                        .url("https://auth.example/api/v1/oauth/start?token=abc")
                        .metadata(Map.of("linkRequestId", "req-1"))
                        .build()
        );

        ProcessingResponse response = handler.handle(command);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.USER_ACTION_REQUIRED);
        assertThat(response.getUrl()).isEqualTo("https://auth.example/api/v1/oauth/start?token=abc");
        assertThat(response.getMetadata()).containsEntry("linkRequestId", "req-1");
    }

    @Test
    void shouldReturnFriendlyFailureWhenAuthClientThrowsTransportError() {
        GitlabAuthServiceClient client = mock(GitlabAuthServiceClient.class);
        LinkGitlabHandler handler = new LinkGitlabHandler(client);
        LinkGitlabCommand command = command();

        when(client.createLink(command.getTelegramUserId(), command.getCorrelationId())).thenThrow(
                new GitlabAuthServiceClientException(
                        "boom",
                        new RuntimeException("connect timeout"),
                        Map.of("reason", "connect timeout")
                )
        );

        ProcessingResponse response = handler.handle(command);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(response.getMessage()).isEqualTo(
                "Сейчас не получается подготовить привязку GitLab. Попробуйте чуть позже."
        );
        assertThat(response.getMetadata()).containsEntry("reason", "connect timeout");
    }

    private LinkGitlabCommand command() {
        LinkGitlabCommand command = new LinkGitlabCommand();
        command.setIntent(SupportedIntent.LINK_GITLAB);
        command.setTelegramUserId("123456");
        command.setChatId("chat-1");
        command.setMessageId("message-1");
        command.setOriginalText("/link_gitlab");
        command.setCorrelationId("corr-123");
        command.setTimestamp(Instant.parse("2026-04-15T12:00:00Z"));
        command.setConfidence(0.99d);
        return command;
    }
}
