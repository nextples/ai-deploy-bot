package org.nextples.gitlabadapterservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.domain.exception.ResourceNotFoundException;
import org.nextples.gitlabadapterservice.domain.model.BuildManifest;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.port.GitLabPipelinePort;

class GetLatestSuccessfulBuildManifestServiceTest {

    @Test
    void shouldParseSnakeCaseBuildManifest() {
        GitLabPipelinePort port = mock(GitLabPipelinePort.class);
        GetLatestSuccessfulBuildManifestService service =
                new GetLatestSuccessfulBuildManifestService(port, new ObjectMapper().findAndRegisterModules());

        when(port.getLatestSuccessfulJobArtifact("project", "main", "publish", "build-manifest.json", GitLabRequestContext.system(null)))
                .thenReturn("""
                        {
                          "service": "backend",
                          "project_path": "animal_ident/aniback",
                          "pipeline_id": 2080,
                          "job_id": 5817,
                          "job_name": "publish",
                          "ref": "main",
                          "sha": "abc123",
                          "image_repository": "registry/backend",
                          "image_tag": "sha-abc123",
                          "image_digest": "sha256:deadbeef",
                          "image_ref": "registry/backend@sha256:deadbeef",
                          "fallback_ref": "registry/backend:latest",
                          "built_at": "2026-04-11T12:25:38Z"
                        }
                        """);

        BuildManifest manifest = service.get(
                "project",
                "main",
                "publish",
                "build-manifest.json",
                GitLabRequestContext.system(null)
        );

        assertThat(manifest.getProjectPath()).isEqualTo("animal_ident/aniback");
        assertThat(manifest.getPipelineId()).isEqualTo(2080L);
        assertThat(manifest.getJobId()).isEqualTo(5817L);
        assertThat(manifest.getJobName()).isEqualTo("publish");
        assertThat(manifest.getImageRef()).isEqualTo("registry/backend@sha256:deadbeef");
    }

    @Test
    void shouldRejectIncompleteBuildManifest() {
        GitLabPipelinePort port = mock(GitLabPipelinePort.class);
        GetLatestSuccessfulBuildManifestService service =
                new GetLatestSuccessfulBuildManifestService(port, new ObjectMapper().findAndRegisterModules());

        when(port.getLatestSuccessfulJobArtifact("project", "main", "publish", "build-manifest.json", GitLabRequestContext.system(null)))
                .thenReturn("""
                        {
                          "service": "backend",
                          "ref": "main",
                          "sha": "abc123"
                        }
                        """);

        assertThatThrownBy(() -> service.get(
                "project",
                "main",
                "publish",
                "build-manifest.json",
                GitLabRequestContext.system(null)
        ))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCodes.GITLAB_RESOURCE_NOT_FOUND);
    }

    @Test
    void shouldDeriveImageRefFromRepositoryAndDigest() {
        GitLabPipelinePort port = mock(GitLabPipelinePort.class);
        GetLatestSuccessfulBuildManifestService service =
                new GetLatestSuccessfulBuildManifestService(port, new ObjectMapper().findAndRegisterModules());

        when(port.getLatestSuccessfulJobArtifact("project", "main", "publish", "build-manifest.json", GitLabRequestContext.system(null)))
                .thenReturn("""
                        {
                          "service": "neural",
                          "project_path": "animal_ident/tiger_neural",
                          "pipeline_id": 2060,
                          "job_id": 5793,
                          "job_name": "build-and-push-image",
                          "ref": "main",
                          "sha": "dbd5b552",
                          "image_repository": "registry/neural",
                          "image_tag": "sha-dbd5b552",
                          "image_digest": "sha256:2446aab1",
                          "built_at": "2026-04-08T07:13:43Z"
                        }
                        """);

        BuildManifest manifest = service.get(
                "project",
                "main",
                "publish",
                "build-manifest.json",
                GitLabRequestContext.system(null)
        );

        assertThat(manifest.getImageRef()).isEqualTo("registry/neural@sha256:2446aab1");
        assertThat(manifest.getFallbackRef()).isEqualTo("registry/neural:sha-dbd5b552");
    }
}
