package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import org.nextples.releasemanagementservice.domain.model.PipelineState;
import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseFailureReason;
import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.GitLabIntegrationPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseRepositoryPort;
import org.nextples.releasemanagementservice.support.TestDataFactory;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RefreshDeploymentServiceTest {

    private static final org.nextples.releasemanagementservice.domain.model.ActorContext USER_CONTEXT =
            org.nextples.releasemanagementservice.domain.model.ActorContext.user("123456789");

    @Test
    void shouldClassifyFailedPipelineAsInvalidAndPersistLogs() {
        UUID releaseId = UUID.randomUUID();
        UUID deploymentId = UUID.randomUUID();
        Deployment deployment = Deployment.builder()
                .id(deploymentId)
                .releaseId(releaseId)
                .pipelineId(1234L)
                .status(DeploymentStatus.REQUESTED)
                .requestedAt(Instant.parse("2026-04-13T10:00:00Z"))
                .updatedAt(Instant.parse("2026-04-13T10:00:00Z"))
                .build();
        Release release = Release.builder()
                .id(releaseId)
                .releaseVersion("2026.04.13_001")
                .releaseFingerprint("fp")
                .environment("test")
                .actorTelegramUserId("123456789")
                .status(ReleaseStatus.DEPLOY_REQUESTED)
                .createdAt(Instant.parse("2026-04-13T10:00:00Z"))
                .updatedAt(Instant.parse("2026-04-13T10:00:00Z"))
                .items(List.of())
                .build();

        DeploymentRepositoryPort deploymentRepositoryPort = mock(DeploymentRepositoryPort.class);
        ReleaseRepositoryPort releaseRepositoryPort = mock(ReleaseRepositoryPort.class);
        GitLabIntegrationPort gitLabIntegrationPort = mock(GitLabIntegrationPort.class);
        FailedJobLogService failedJobLogService = mock(FailedJobLogService.class);

        when(deploymentRepositoryPort.findById(deploymentId)).thenReturn(Optional.of(deployment));
        when(releaseRepositoryPort.findById(releaseId)).thenReturn(Optional.of(release));
        when(deploymentRepositoryPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(releaseRepositoryPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(gitLabIntegrationPort.getPipeline(1234L, USER_CONTEXT)).thenReturn(PipelineState.builder()
                .pipelineId(1234L)
                .status("failed")
                .createdAt(Instant.parse("2026-04-13T10:05:00Z"))
                .finishedAt(Instant.parse("2026-04-13T10:10:00Z"))
                .build());
        when(gitLabIntegrationPort.getPipelineFailureLogs(1234L, USER_CONTEXT))
                .thenReturn(List.of(TestDataFactory.failedJobLog(1L)));

        RefreshDeploymentService service = new RefreshDeploymentService(
                deploymentRepositoryPort,
                releaseRepositoryPort,
                gitLabIntegrationPort,
                failedJobLogService,
                Clock.fixed(Instant.parse("2026-04-13T10:11:00Z"), ZoneOffset.UTC)
        );

        ReleaseAggregate result = service.refresh(deploymentId);

        assertThat(result.getDeployment().getStatus()).isEqualTo(DeploymentStatus.FAILED);
        assertThat(result.getDeployment().getFailureReason()).isEqualTo(ReleaseFailureReason.DEPLOY_FAILED);
        assertThat(result.getRelease().getStatus()).isEqualTo(ReleaseStatus.INVALID);
        verify(failedJobLogService).replace(deploymentId, 1234L, List.of(TestDataFactory.failedJobLog(1L)));
    }
}
