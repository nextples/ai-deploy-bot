package org.nextples.gitlabadapterservice.infrastructure.webhook;

import org.nextples.gitlabadapterservice.common.util.MessageCatalog;
import org.nextples.gitlabadapterservice.common.util.SecretMaskingUtils;
import org.nextples.gitlabadapterservice.common.util.WebhookEventNames;
import org.nextples.gitlabadapterservice.config.GitLabProperties;
import org.nextples.gitlabadapterservice.domain.exception.WebhookValidationException;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabPipelineWebhookPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class GitLabWebhookHeaderValidator {

    private final GitLabProperties gitLabProperties;

    public void validate(String gitLabEvent, String webhookSecret, GitLabPipelineWebhookPayload payload) {
        validateEventHeader(gitLabEvent);
        validateWebhookSecret(webhookSecret);
        validatePayloadKind(payload);
    }

    private void validateEventHeader(String gitLabEvent) {
        if (!StringUtils.hasText(gitLabEvent)) {
            throw new WebhookValidationException(MessageCatalog.WEBHOOK_EVENT_HEADER_MISSING);
        }
        if (!WebhookEventNames.PIPELINE_HOOK.equals(gitLabEvent)) {
            throw new WebhookValidationException(MessageCatalog.WEBHOOK_EVENT_UNSUPPORTED);
        }
    }

    private void validateWebhookSecret(String webhookSecret) {
        if (!StringUtils.hasText(gitLabProperties.getWebhookSecret())) {
            return;
        }
        if (!gitLabProperties.getWebhookSecret().equals(webhookSecret)) {
            throw new WebhookValidationException(
                    MessageCatalog.WEBHOOK_SECRET_INVALID + ": provided="
                            + SecretMaskingUtils.maskValue(webhookSecret)
            );
        }
    }

    private void validatePayloadKind(GitLabPipelineWebhookPayload payload) {
        if (payload == null || !WebhookEventNames.PIPELINE_OBJECT_KIND.equals(payload.getObjectKind())) {
            throw new WebhookValidationException(MessageCatalog.WEBHOOK_EVENT_KIND_MISMATCH);
        }
    }
}
