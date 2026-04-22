package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.config.ReleaseManagementProperties;
import org.nextples.releasemanagementservice.domain.exception.BuildManifestNotFoundException;
import org.nextples.releasemanagementservice.domain.exception.PipelineCreationFailedException;
import org.nextples.releasemanagementservice.domain.model.ActorContext;
import org.nextples.releasemanagementservice.domain.model.PipelineState;
import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseItem;
import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import org.nextples.releasemanagementservice.domain.model.ServiceKey;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.GitLabIntegrationPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseItemRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseRepositoryPort;
import org.nextples.releasemanagementservice.support.TestDataFactory;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InitiateReleaseServiceTest {

    private static final ActorContext USER_CONTEXT = ActorContext.user("123456789");
    private static final ActorContext SYSTEM_CONTEXT = ActorContext.system();

    private ReleaseManagementProperties properties;
    private GitLabIntegrationPort gitLabIntegrationPort;
    private ReleaseRepositoryPort releaseRepositoryPort;
    private ReleaseItemRepositoryPort releaseItemRepositoryPort;
    private DeploymentRepositoryPort deploymentRepositoryPort;
    private ReleaseVersionGeneratorService releaseVersionGeneratorService;
    private ReleaseFingerprintService releaseFingerprintService;

    @BeforeEach
    void setUp() {
        properties = new ReleaseManagementProperties();
        properties.getInfrastructure().setDeployRef("master");
        properties.getServiceConfigs().put("backend", serviceConfig("backend", "group/backend"));
        properties.getServiceConfigs().put("frontend", serviceConfig("frontend", "group/frontend"));
        properties.getServiceConfigs().put("neural", serviceConfig("neural", "group/neural"));

        gitLabIntegrationPort = mock(GitLabIntegrationPort.class);
        releaseRepositoryPort = mock(ReleaseRepositoryPort.class);
        releaseItemRepositoryPort = mock(ReleaseItemRepositoryPort.class);
        deploymentRepositoryPort = mock(DeploymentRepositoryPort.class);
        releaseVersionGeneratorService = mock(ReleaseVersionGeneratorService.class);
        releaseFingerprintService = new ReleaseFingerprintService();

        when(releaseRepositoryPort.save(any(Release.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(releaseItemRepositoryPort.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(deploymentRepositoryPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(releaseVersionGeneratorService.generate()).thenReturn("2026.04.13_001");
    }

    @Test
    void shouldInitiateReleaseFromLatestSuccessfulBuildManifests() {
        when(gitLabIntegrationPort.getLatestSuccessfulBuildManifest("group/backend", "master", "build-image", ServiceKey.BACKEND, USER_CONTEXT))
                .thenReturn(Optional.of(TestDataFactory.buildManifest(ServiceKey.BACKEND, "registry/backend@sha256:111")));
        when(gitLabIntegrationPort.getLatestSuccessfulBuildManifest("group/frontend", "master", "build-image", ServiceKey.FRONTEND, USER_CONTEXT))
                .thenReturn(Optional.of(TestDataFactory.buildManifest(ServiceKey.FRONTEND, "registry/frontend@sha256:222")));
        when(gitLabIntegrationPort.getLatestSuccessfulBuildManifest("group/neural", "master", "build-image", ServiceKey.NEURAL, USER_CONTEXT))
                .thenReturn(Optional.of(TestDataFactory.buildManifest(ServiceKey.NEURAL, "registry/neural@sha256:333")));
        when(gitLabIntegrationPort.createDeployPipeline(
                eq("test"),
                eq("2026.04.13_001"),
                any(String.class),
                eq("registry/backend@sha256:111"),
                eq("registry/frontend@sha256:222"),
                eq("registry/neural@sha256:333"),
                eq("master"),
                eq(USER_CONTEXT)
        )).thenReturn(PipelineState.builder().pipelineId(1234L).status("pending").createdAt(Instant.now()).build());

        InitiateReleaseService service = new InitiateReleaseService(
                properties,
                gitLabIntegrationPort,
                releaseRepositoryPort,
                releaseItemRepositoryPort,
                deploymentRepositoryPort,
                releaseVersionGeneratorService,
                releaseFingerprintService,
                Clock.fixed(Instant.parse("2026-04-13T12:00:00Z"), ZoneOffset.UTC)
        );

        ReleaseAggregate result = service.initiate("test", "123456789", "chat-42");

        assertThat(result.getRelease().getReleaseVersion()).isEqualTo("2026.04.13_001");
        assertThat(result.getRelease().getActorTelegramUserId()).isEqualTo("123456789");
        assertThat(result.getRelease().getChatId()).isEqualTo("chat-42");
        assertThat(result.getRelease().getStatus()).isEqualTo(ReleaseStatus.DEPLOY_REQUESTED);
        assertThat(result.getRelease().getItems()).extracting(ReleaseItem::getServiceKey)
                .containsExactly(ServiceKey.BACKEND, ServiceKey.FRONTEND, ServiceKey.NEURAL);
        assertThat(result.getDeployment().getPipelineId()).isEqualTo(1234L);

        ArgumentCaptor<Release> releaseCaptor = ArgumentCaptor.forClass(Release.class);
        verify(releaseRepositoryPort, org.mockito.Mockito.atLeastOnce()).save(releaseCaptor.capture());
        assertThat(releaseCaptor.getAllValues().getLast().getStatus()).isEqualTo(ReleaseStatus.DEPLOY_REQUESTED);
    }

    @Test
    void shouldFailWhenAnyManifestIsMissing() {
        when(gitLabIntegrationPort.getLatestSuccessfulBuildManifest("group/backend", "master", "build-image", ServiceKey.BACKEND, SYSTEM_CONTEXT))
                .thenReturn(Optional.empty());
        when(gitLabIntegrationPort.getLatestSuccessfulBuildManifest("group/frontend", "master", "build-image", ServiceKey.FRONTEND, SYSTEM_CONTEXT))
                .thenReturn(Optional.of(TestDataFactory.buildManifest(ServiceKey.FRONTEND, "registry/frontend@sha256:222")));
        when(gitLabIntegrationPort.getLatestSuccessfulBuildManifest("group/neural", "master", "build-image", ServiceKey.NEURAL, SYSTEM_CONTEXT))
                .thenReturn(Optional.of(TestDataFactory.buildManifest(ServiceKey.NEURAL, "registry/neural@sha256:333")));

        InitiateReleaseService service = new InitiateReleaseService(
                properties,
                gitLabIntegrationPort,
                releaseRepositoryPort,
                releaseItemRepositoryPort,
                deploymentRepositoryPort,
                releaseVersionGeneratorService,
                releaseFingerprintService,
                Clock.fixed(Instant.parse("2026-04-13T12:00:00Z"), ZoneOffset.UTC)
        );

        assertThatThrownBy(() -> service.initiate("test", null, null))
                .isInstanceOf(BuildManifestNotFoundException.class)
                .hasMessage("Failed to build release from current master state");

        verify(releaseRepositoryPort, never()).save(any());
        verify(releaseItemRepositoryPort, never()).saveAll(any());
        verify(deploymentRepositoryPort, never()).save(any());
    }

    @Test
    void shouldMarkReleaseAsFailedWhenDeployPipelineCreationFails() {
        when(gitLabIntegrationPort.getLatestSuccessfulBuildManifest("group/backend", "master", "build-image", ServiceKey.BACKEND, SYSTEM_CONTEXT))
                .thenReturn(Optional.of(TestDataFactory.buildManifest(ServiceKey.BACKEND, "registry/backend@sha256:111")));
        when(gitLabIntegrationPort.getLatestSuccessfulBuildManifest("group/frontend", "master", "build-image", ServiceKey.FRONTEND, SYSTEM_CONTEXT))
                .thenReturn(Optional.of(TestDataFactory.buildManifest(ServiceKey.FRONTEND, "registry/frontend@sha256:222")));
        when(gitLabIntegrationPort.getLatestSuccessfulBuildManifest("group/neural", "master", "build-image", ServiceKey.NEURAL, SYSTEM_CONTEXT))
                .thenReturn(Optional.of(TestDataFactory.buildManifest(ServiceKey.NEURAL, "registry/neural@sha256:333")));
        when(gitLabIntegrationPort.createDeployPipeline(
                eq("test"),
                eq("2026.04.13_001"),
                any(String.class),
                eq("registry/backend@sha256:111"),
                eq("registry/frontend@sha256:222"),
                eq("registry/neural@sha256:333"),
                eq("master"),
                eq(SYSTEM_CONTEXT)
        )).thenThrow(new PipelineCreationFailedException("boom"));

        InitiateReleaseService service = new InitiateReleaseService(
                properties,
                gitLabIntegrationPort,
                releaseRepositoryPort,
                releaseItemRepositoryPort,
                deploymentRepositoryPort,
                releaseVersionGeneratorService,
                releaseFingerprintService,
                Clock.fixed(Instant.parse("2026-04-13T12:00:00Z"), ZoneOffset.UTC)
        );

        assertThatThrownBy(() -> service.initiate("test", null, null))
                .isInstanceOf(PipelineCreationFailedException.class);

        ArgumentCaptor<Release> releaseCaptor = ArgumentCaptor.forClass(Release.class);
        verify(releaseRepositoryPort, org.mockito.Mockito.atLeast(2)).save(releaseCaptor.capture());
        assertThat(releaseCaptor.getAllValues().getLast().getStatus()).isEqualTo(ReleaseStatus.FAILED);
    }

    private ReleaseManagementProperties.ServiceConfig serviceConfig(String serviceKey, String projectIdOrPath) {
        ReleaseManagementProperties.ServiceConfig config = new ReleaseManagementProperties.ServiceConfig();
        config.setServiceKey(serviceKey);
        config.setProjectIdOrPath(projectIdOrPath);
        config.setRef("master");
        config.setJobName("build-image");
        return config;
    }
}
