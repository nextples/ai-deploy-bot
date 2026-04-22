package org.nextples.telegramadapterservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.nextples.telegramadapterservice.infrastructure.intent.dto.IntentProcessorResponse;
import org.nextples.telegramadapterservice.infrastructure.intent.dto.IntentProcessorStatus;

class TelegramResponseFormatterTest {

    @Test
    void shouldIncludeClickableGitlabLinkAndCopyableFallback() {
        TelegramResponseFormatter formatter = new TelegramResponseFormatter();
        IntentProcessorResponse response = new IntentProcessorResponse();
        response.setStatus(IntentProcessorStatus.USER_ACTION_REQUIRED);
        response.setCommandType("LINK_GITLAB");
        response.setMessage("Откройте ссылку для привязки GitLab.");
        response.setUrl("https://auth.example/link?token=abc&state=xyz");
        response.setMetadata(Map.of("linkRequestId", "req-1"));

        String result = formatter.format(response);

        assertThat(result).contains("Откройте ссылку для привязки GitLab.");
        assertThat(result).contains("Link request ID: req-1");
        assertThat(result).contains("<a href=\"https://auth.example/link?token=abc&amp;state=xyz\">");
        assertThat(result).contains("Открыть страницу привязки GitLab");
        assertThat(result).contains("<code>https://auth.example/link?token=abc&amp;state=xyz</code>");
    }

    @Test
    void shouldEscapeHtmlInMessageMetadataAndUrl() {
        TelegramResponseFormatter formatter = new TelegramResponseFormatter();
        IntentProcessorResponse response = new IntentProcessorResponse();
        response.setStatus(IntentProcessorStatus.SUCCESS);
        response.setMessage("Статус <ok>");
        response.setUrl("https://example.com/?q=<tag>");
        response.setMetadata(Map.of("pipelineId", "<42>"));

        String result = formatter.format(response);

        assertThat(result).contains("Статус &lt;ok&gt;");
        assertThat(result).contains("Pipeline ID: &lt;42&gt;");
        assertThat(result).contains("<code>https://example.com/?q=&lt;tag&gt;</code>");
    }
}
