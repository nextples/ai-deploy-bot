package org.nextples.gitlabadapterservice.infrastructure.webhook;

import org.nextples.gitlabadapterservice.common.util.WebhookEventNames;
import org.nextples.gitlabadapterservice.config.GitLabProperties;
import org.nextples.gitlabadapterservice.domain.exception.WebhookValidationException;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabPipelineWebhookPayload;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GitLabWebhookHeaderValidatorTest {

    @Test
    void shouldAcceptValidPipelineWebhook() {
        GitLabProperties properties = new GitLabProperties();
        properties.setWebhookSecret("secret");
        GitLabWebhookHeaderValidator validator = new GitLabWebhookHeaderValidator(properties);

        assertThatCode(() -> validator.validate(
                WebhookEventNames.PIPELINE_HOOK,
                "secret",
                payload()
        )).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectInvalidSecret() {
        GitLabProperties properties = new GitLabProperties();
        properties.setWebhookSecret("secret");
        GitLabWebhookHeaderValidator validator = new GitLabWebhookHeaderValidator(properties);

        assertThatThrownBy(() -> validator.validate(
                WebhookEventNames.PIPELINE_HOOK,
                "wrong-secret",
                payload()
        )).isInstanceOf(WebhookValidationException.class);
    }

    @Test
    void shouldRejectUnsupportedEventType() {
        GitLabProperties properties = new GitLabProperties();
        GitLabWebhookHeaderValidator validator = new GitLabWebhookHeaderValidator(properties);

        assertThatThrownBy(() -> validator.validate(
                "Push Hook",
                null,
                payload()
        )).isInstanceOf(WebhookValidationException.class);
    }

    private GitLabPipelineWebhookPayload payload() {
        GitLabPipelineWebhookPayload payload = new GitLabPipelineWebhookPayload();
        payload.setObjectKind(WebhookEventNames.PIPELINE_OBJECT_KIND);
        return payload;
    }
}
