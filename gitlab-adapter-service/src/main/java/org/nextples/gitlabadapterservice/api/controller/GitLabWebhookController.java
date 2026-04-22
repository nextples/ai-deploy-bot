package org.nextples.gitlabadapterservice.api.controller;

import org.nextples.gitlabadapterservice.application.service.HandlePipelineWebhookService;
import org.nextples.gitlabadapterservice.common.util.ApiPaths;
import org.nextples.gitlabadapterservice.common.util.GitLabHeaderNames;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabPipelineWebhookPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.API_BASE)
public class GitLabWebhookController {

    private final HandlePipelineWebhookService handlePipelineWebhookService;

    @PostMapping("/webhooks/pipeline")
    public ResponseEntity<Void> handlePipelineWebhook(
            @RequestHeader(name = GitLabHeaderNames.X_GITLAB_EVENT, required = false) String gitLabEvent,
            @RequestHeader(name = GitLabHeaderNames.X_GITLAB_TOKEN, required = false) String webhookSecret,
            @RequestBody GitLabPipelineWebhookPayload payload
    ) {
        handlePipelineWebhookService.handle(gitLabEvent, webhookSecret, payload);
        return ResponseEntity.accepted().build();
    }
}
