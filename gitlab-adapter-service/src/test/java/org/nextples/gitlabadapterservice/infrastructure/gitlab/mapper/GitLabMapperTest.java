package org.nextples.gitlabadapterservice.infrastructure.gitlab.mapper;

import org.nextples.gitlabadapterservice.common.util.GitLabVariableNames;
import org.nextples.gitlabadapterservice.common.util.WebhookEventNames;
import org.nextples.gitlabadapterservice.domain.model.ReleasePipelineCommand;
import org.nextples.gitlabadapterservice.domain.model.ReleasePipelineVariables;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabJobResponse;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabPipelineResponse;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabPipelineWebhookPayload;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GitLabMapperTest {

    private final GitLabMapper mapper = new GitLabMapper();

    @Test
    void shouldMapCommandToCreatePipelineRequest() {
        ReleasePipelineCommand command = ReleasePipelineCommand.builder()
                .projectIdOrPath("group/infrastructure")
                .ref("master")
                .variables(ReleasePipelineVariables.builder()
                        .deployEnvironment("test")
                        .releaseId("release-1")
                        .releaseFingerprint("fp-1")
                        .backendImageRef("backend@sha256:1")
                        .frontendImageRef("frontend@sha256:2")
                        .neuralImageRef("neural@sha256:3")
                        .build())
                .build();

        var request = mapper.toCreatePipelineRequest(command);

        assertThat(request.getRef()).isEqualTo("master");
        assertThat(request.getVariables())
                .containsOnlyKeys(
                        GitLabVariableNames.DEPLOY_ENVIRONMENT,
                        GitLabVariableNames.RELEASE_ID,
                        GitLabVariableNames.RELEASE_FINGERPRINT,
                        GitLabVariableNames.BACKEND_IMAGE_REF,
                        GitLabVariableNames.FRONTEND_IMAGE_REF,
                        GitLabVariableNames.NEURAL_IMAGE_REF
                );
        assertThat(request.getVariables())
                .containsEntry(GitLabVariableNames.DEPLOY_ENVIRONMENT, "test")
                .containsEntry(GitLabVariableNames.RELEASE_ID, "release-1");
    }

    @Test
    void shouldMapPipelineResponseToPipelineInfo() {
        GitLabPipelineResponse response = new GitLabPipelineResponse();
        response.setId(1234L);
        response.setIid(77L);
        response.setProjectId(99L);
        response.setStatus("pending");
        response.setRef("master");
        response.setSha("abc123");
        response.setWebUrl(URI.create("https://gitlab.example.local/pipelines/1234"));
        response.setCreatedAt(Instant.parse("2026-04-11T12:00:00Z"));
        response.setUpdatedAt(Instant.parse("2026-04-11T12:01:00Z"));

        var pipelineInfo = mapper.toPipelineInfo(response);

        assertThat(pipelineInfo.getId()).isEqualTo(1234L);
        assertThat(pipelineInfo.getProjectId()).isEqualTo(99L);
        assertThat(pipelineInfo.getWebUrl()).hasToString("https://gitlab.example.local/pipelines/1234");
    }

    @Test
    void shouldMapJobResponsesToJobInfos() {
        GitLabJobResponse jobResponse = new GitLabJobResponse();
        jobResponse.setId(987L);
        jobResponse.setName("deploy_test_api");
        jobResponse.setStage("deploy");
        jobResponse.setStatus("running");
        jobResponse.setAllowFailure(false);
        jobResponse.setWebUrl(URI.create("https://gitlab.example.local/jobs/987"));
        jobResponse.setStartedAt(Instant.parse("2026-04-11T12:00:15Z"));

        var jobs = mapper.toJobInfos(List.of(jobResponse));

        assertThat(jobs).hasSize(1);
        assertThat(jobs.get(0).getId()).isEqualTo(987L);
        assertThat(jobs.get(0).isAllowFailure()).isFalse();
    }

    @Test
    void shouldMapWebhookPayloadToPipelineEvent() {
        GitLabPipelineWebhookPayload payload = new GitLabPipelineWebhookPayload();
        payload.setObjectKind(WebhookEventNames.PIPELINE_OBJECT_KIND);
        payload.setProjectId(99L);
        GitLabPipelineWebhookPayload.ObjectAttributes attributes = new GitLabPipelineWebhookPayload.ObjectAttributes();
        attributes.setId(1234L);
        attributes.setStatus("success");
        attributes.setRef("master");
        attributes.setSha("abc123");
        attributes.setCreatedAt("2026-04-11 12:00:00 UTC");
        attributes.setFinishedAt("2026-04-11 12:05:00 UTC");
        payload.setObjectAttributes(attributes);

        var event = mapper.toPipelineEvent(WebhookEventNames.PIPELINE_HOOK, payload);

        assertThat(event.getProjectId()).isEqualTo(99L);
        assertThat(event.getPipelineId()).isEqualTo(1234L);
        assertThat(event.getCreatedAt()).isEqualTo(Instant.parse("2026-04-11T12:00:00Z"));
        assertThat(event.getFinishedAt()).isEqualTo(Instant.parse("2026-04-11T12:05:00Z"));
    }
}
