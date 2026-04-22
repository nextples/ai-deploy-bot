package org.nextples.gitlabadapterservice.infrastructure.gitlab.mapper;

import org.nextples.gitlabadapterservice.common.util.GitLabVariableNames;
import org.nextples.gitlabadapterservice.common.util.WebhookEventNames;
import org.nextples.gitlabadapterservice.domain.model.JobInfo;
import org.nextples.gitlabadapterservice.domain.model.PipelineEvent;
import org.nextples.gitlabadapterservice.domain.model.PipelineInfo;
import org.nextples.gitlabadapterservice.domain.model.ReleasePipelineCommand;
import org.nextples.gitlabadapterservice.domain.model.ReleasePipelineVariables;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabCreatePipelineRequest;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabJobResponse;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabPipelineResponse;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabPipelineWebhookPayload;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class GitLabMapper {

    private static final DateTimeFormatter GITLAB_WEBHOOK_UTC_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'");

    public GitLabCreatePipelineRequest toCreatePipelineRequest(ReleasePipelineCommand command) {
        ReleasePipelineVariables variables = command.getVariables();
        Map<String, String> gitLabVariables = new LinkedHashMap<>();
        gitLabVariables.put(GitLabVariableNames.DEPLOY_ENVIRONMENT, variables.getDeployEnvironment());
        gitLabVariables.put(GitLabVariableNames.RELEASE_ID, variables.getReleaseId());
        gitLabVariables.put(GitLabVariableNames.RELEASE_FINGERPRINT, variables.getReleaseFingerprint());
        gitLabVariables.put(GitLabVariableNames.BACKEND_IMAGE_REF, variables.getBackendImageRef());
        gitLabVariables.put(GitLabVariableNames.FRONTEND_IMAGE_REF, variables.getFrontendImageRef());
        gitLabVariables.put(GitLabVariableNames.NEURAL_IMAGE_REF, variables.getNeuralImageRef());
        return GitLabCreatePipelineRequest.builder()
                .ref(command.getRef())
                .variables(gitLabVariables)
                .build();
    }

    public PipelineInfo toPipelineInfo(GitLabPipelineResponse response) {
        return PipelineInfo.builder()
                .id(response.getId())
                .iid(response.getIid())
                .projectId(response.getProjectId())
                .status(response.getStatus())
                .ref(response.getRef())
                .sha(response.getSha())
                .webUrl(response.getWebUrl())
                .createdAt(response.getCreatedAt())
                .updatedAt(response.getUpdatedAt())
                .finishedAt(response.getFinishedAt())
                .build();
    }

    public List<JobInfo> toJobInfos(List<GitLabJobResponse> responses) {
        return responses.stream().map(this::toJobInfo).toList();
    }

    public JobInfo toJobInfo(GitLabJobResponse response) {
        return JobInfo.builder()
                .id(response.getId())
                .name(response.getName())
                .stage(response.getStage())
                .status(response.getStatus())
                .allowFailure(response.isAllowFailure())
                .webUrl(response.getWebUrl())
                .startedAt(response.getStartedAt())
                .finishedAt(response.getFinishedAt())
                .build();
    }

    public PipelineEvent toPipelineEvent(String eventType, GitLabPipelineWebhookPayload payload) {
        GitLabPipelineWebhookPayload.ObjectAttributes objectAttributes = payload.getObjectAttributes();
        return PipelineEvent.builder()
                .eventType(eventType)
                .projectId(resolveProjectId(payload))
                .pipelineId(objectAttributes != null ? objectAttributes.getId() : null)
                .status(objectAttributes != null ? objectAttributes.getStatus() : null)
                .ref(objectAttributes != null ? objectAttributes.getRef() : null)
                .sha(objectAttributes != null ? objectAttributes.getSha() : null)
                .createdAt(objectAttributes != null ? parseWebhookInstant(objectAttributes.getCreatedAt()) : null)
                .finishedAt(objectAttributes != null ? parseWebhookInstant(objectAttributes.getFinishedAt()) : null)
                .rawObjectKind(payload.getObjectKind() != null ? payload.getObjectKind() : WebhookEventNames.PIPELINE_OBJECT_KIND)
                .build();
    }

    private Long resolveProjectId(GitLabPipelineWebhookPayload payload) {
        if (payload.getProjectId() != null) {
            return payload.getProjectId();
        }
        return payload.getProject() != null ? payload.getProject().getId() : null;
    }

    private Instant parseWebhookInstant(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException ignored) {
            return LocalDateTime.parse(value, GITLAB_WEBHOOK_UTC_FORMAT).toInstant(ZoneOffset.UTC);
        }
    }
}
