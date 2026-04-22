package org.nextples.releasemanagementservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseFailureReason;
import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseRepositoryPort;
import org.nextples.releasemanagementservice.support.TestDataFactory;

class GetReleaseStatusByVersionServiceTest {

    @Test
    void shouldRefreshActiveDeploymentBeforeReturningSnapshot() {
        UUID releaseId = UUID.randomUUID();
        UUID deploymentId = UUID.randomUUID();
        String releaseVersion = "2026.04.20_003";

        Release release = release(releaseId, releaseVersion, ReleaseStatus.DEPLOY_REQUESTED, null);
        Deployment deployment = deployment(deploymentId, releaseId, DeploymentStatus.REQUESTED, null);
        Release refreshedRelease = release(releaseId, releaseVersion, ReleaseStatus.DEPLOYED, null);
        Deployment refreshedDeployment = deployment(deploymentId, releaseId, DeploymentStatus.SUCCEEDED, null);

        ReleaseRepositoryPort releaseRepositoryPort = mock(ReleaseRepositoryPort.class);
        DeploymentRepositoryPort deploymentRepositoryPort = mock(DeploymentRepositoryPort.class);
        FailedJobLogService failedJobLogService = mock(FailedJobLogService.class);
        RefreshDeploymentService refreshDeploymentService = mock(RefreshDeploymentService.class);

        when(releaseRepositoryPort.findByReleaseVersion(releaseVersion)).thenReturn(Optional.of(release));
        when(deploymentRepositoryPort.findByReleaseId(releaseId)).thenReturn(Optional.of(deployment), Optional.of(refreshedDeployment));
        when(releaseRepositoryPort.findById(releaseId)).thenReturn(Optional.of(refreshedRelease));
        when(failedJobLogService.getByReleaseId(releaseId)).thenReturn(List.of());

        GetReleaseStatusByVersionService service = new GetReleaseStatusByVersionService(
                releaseRepositoryPort,
                deploymentRepositoryPort,
                failedJobLogService,
                refreshDeploymentService
        );

        ReleaseStatusSnapshot snapshot = service.get(releaseVersion);

        assertThat(snapshot.getRelease().getStatus()).isEqualTo(ReleaseStatus.DEPLOYED);
        assertThat(snapshot.getDeployment().getStatus()).isEqualTo(DeploymentStatus.SUCCEEDED);
        verify(refreshDeploymentService).refresh(deploymentId);
    }

    @Test
    void shouldLoadStatusByPipelineId() {
        UUID releaseId = UUID.randomUUID();
        UUID deploymentId = UUID.randomUUID();

        Release release = release(releaseId, "2026.04.20_003", ReleaseStatus.DEPLOY_REQUESTED, null);
        Deployment deployment = deployment(deploymentId, releaseId, DeploymentStatus.REQUESTED, null);

        ReleaseRepositoryPort releaseRepositoryPort = mock(ReleaseRepositoryPort.class);
        DeploymentRepositoryPort deploymentRepositoryPort = mock(DeploymentRepositoryPort.class);
        FailedJobLogService failedJobLogService = mock(FailedJobLogService.class);
        RefreshDeploymentService refreshDeploymentService = mock(RefreshDeploymentService.class);

        when(releaseRepositoryPort.findByPipelineId(2118L)).thenReturn(Optional.of(release));
        when(releaseRepositoryPort.findById(releaseId)).thenReturn(Optional.of(release));
        when(deploymentRepositoryPort.findByReleaseId(releaseId)).thenReturn(Optional.of(deployment));
        when(failedJobLogService.getByReleaseId(releaseId)).thenReturn(List.of());

        GetReleaseStatusByVersionService service = new GetReleaseStatusByVersionService(
                releaseRepositoryPort,
                deploymentRepositoryPort,
                failedJobLogService,
                refreshDeploymentService
        );

        ReleaseStatusSnapshot snapshot = service.getByPipelineId(2118L);

        assertThat(snapshot.getRelease().getReleaseVersion()).isEqualTo("2026.04.20_003");
        assertThat(snapshot.getDeployment().getPipelineId()).isEqualTo(2118L);
    }

    @Test
    void shouldBackfillFailureLogsForFailedDeploymentWhenLogsMissing() {
        UUID releaseId = UUID.randomUUID();
        UUID deploymentId = UUID.randomUUID();
        String releaseVersion = "2026.04.20_004";

        Release release = release(releaseId, releaseVersion, ReleaseStatus.INVALID, ReleaseFailureReason.DEPLOY_FAILED);
        Deployment deployment = deployment(deploymentId, releaseId, DeploymentStatus.FAILED, ReleaseFailureReason.DEPLOY_FAILED);
        List<org.nextples.releasemanagementservice.domain.model.FailedJobLog> logs = List.of(TestDataFactory.failedJobLog(77L));

        ReleaseRepositoryPort releaseRepositoryPort = mock(ReleaseRepositoryPort.class);
        DeploymentRepositoryPort deploymentRepositoryPort = mock(DeploymentRepositoryPort.class);
        FailedJobLogService failedJobLogService = mock(FailedJobLogService.class);
        RefreshDeploymentService refreshDeploymentService = mock(RefreshDeploymentService.class);

        when(releaseRepositoryPort.findByReleaseVersion(releaseVersion)).thenReturn(Optional.of(release));
        when(deploymentRepositoryPort.findByReleaseId(releaseId)).thenReturn(Optional.of(deployment), Optional.of(deployment));
        when(releaseRepositoryPort.findById(releaseId)).thenReturn(Optional.of(release));
        when(failedJobLogService.getByReleaseId(releaseId)).thenReturn(List.of(), logs);

        GetReleaseStatusByVersionService service = new GetReleaseStatusByVersionService(
                releaseRepositoryPort,
                deploymentRepositoryPort,
                failedJobLogService,
                refreshDeploymentService
        );

        ReleaseStatusSnapshot snapshot = service.get(releaseVersion);

        assertThat(snapshot.getFailedJobLogs()).containsExactlyElementsOf(logs);
        verify(refreshDeploymentService).refresh(deploymentId);
    }

    @Test
    void shouldReturnPersistedFailedLogsWithoutRefreshingTerminalDeployment() {
        UUID releaseId = UUID.randomUUID();
        UUID deploymentId = UUID.randomUUID();
        String releaseVersion = "2026.04.20_005";

        Release release = release(releaseId, releaseVersion, ReleaseStatus.INVALID, ReleaseFailureReason.DEPLOY_FAILED);
        Deployment deployment = deployment(deploymentId, releaseId, DeploymentStatus.FAILED, ReleaseFailureReason.DEPLOY_FAILED);
        List<org.nextples.releasemanagementservice.domain.model.FailedJobLog> logs = List.of(TestDataFactory.failedJobLog(88L));

        ReleaseRepositoryPort releaseRepositoryPort = mock(ReleaseRepositoryPort.class);
        DeploymentRepositoryPort deploymentRepositoryPort = mock(DeploymentRepositoryPort.class);
        FailedJobLogService failedJobLogService = mock(FailedJobLogService.class);
        RefreshDeploymentService refreshDeploymentService = mock(RefreshDeploymentService.class);

        when(releaseRepositoryPort.findByReleaseVersion(releaseVersion)).thenReturn(Optional.of(release));
        when(deploymentRepositoryPort.findByReleaseId(releaseId)).thenReturn(Optional.of(deployment));
        when(failedJobLogService.getByReleaseId(releaseId)).thenReturn(logs);

        GetReleaseStatusByVersionService service = new GetReleaseStatusByVersionService(
                releaseRepositoryPort,
                deploymentRepositoryPort,
                failedJobLogService,
                refreshDeploymentService
        );

        ReleaseStatusSnapshot snapshot = service.get(releaseVersion);

        assertThat(snapshot.getFailedJobLogs()).containsExactlyElementsOf(logs);
        verify(refreshDeploymentService, never()).refresh(deploymentId);
    }

    private Release release(
            UUID releaseId,
            String releaseVersion,
            ReleaseStatus status,
            ReleaseFailureReason failureReason
    ) {
        return Release.builder()
                .id(releaseId)
                .releaseVersion(releaseVersion)
                .releaseFingerprint("fingerprint")
                .environment("test")
                .actorTelegramUserId("1001")
                .chatId("chat-42")
                .status(status)
                .failureReason(failureReason)
                .createdAt(Instant.parse("2026-04-20T10:00:00Z"))
                .updatedAt(Instant.parse("2026-04-20T10:05:00Z"))
                .items(List.of())
                .build();
    }

    private Deployment deployment(
            UUID deploymentId,
            UUID releaseId,
            DeploymentStatus status,
            ReleaseFailureReason failureReason
    ) {
        return Deployment.builder()
                .id(deploymentId)
                .releaseId(releaseId)
                .pipelineId(2118L)
                .status(status)
                .failureReason(failureReason)
                .requestedAt(Instant.parse("2026-04-20T10:01:00Z"))
                .startedAt(Instant.parse("2026-04-20T10:02:00Z"))
                .updatedAt(Instant.parse("2026-04-20T10:05:00Z"))
                .build();
    }
}
