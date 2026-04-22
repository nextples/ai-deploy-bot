package org.nextples.gitlabadapterservice.application.service;

import org.nextples.gitlabadapterservice.domain.model.PipelineEvent;
import org.nextples.gitlabadapterservice.domain.port.PipelineEventSinkPort;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabPipelineWebhookPayload;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.mapper.GitLabMapper;
import org.nextples.gitlabadapterservice.infrastructure.webhook.GitLabWebhookHeaderValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HandlePipelineWebhookService {

    private final GitLabWebhookHeaderValidator headerValidator;
    private final GitLabMapper gitLabMapper;
    private final PipelineEventSinkPort pipelineEventSinkPort;

    public PipelineEvent handle(String gitLabEvent, String webhookSecret, GitLabPipelineWebhookPayload payload) {
        headerValidator.validate(gitLabEvent, webhookSecret, payload);
        PipelineEvent event = gitLabMapper.toPipelineEvent(gitLabEvent, payload);
        pipelineEventSinkPort.accept(event);
        return event;
    }
}
