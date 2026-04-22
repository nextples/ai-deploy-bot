package org.nextples.releasemanagementservice.application.service;

import org.nextples.releasemanagementservice.config.ReleaseManagementProperties;
import org.nextples.releasemanagementservice.domain.exception.BuildManifestNotFoundException;
import org.nextples.releasemanagementservice.domain.exception.PipelineCreationFailedException;
import org.nextples.releasemanagementservice.domain.model.ActorContext;
import org.nextples.releasemanagementservice.domain.model.BuildManifest;
import org.nextples.releasemanagementservice.domain.model.Deployment;
import org.nextples.releasemanagementservice.domain.model.DeploymentStatus;
import org.nextples.releasemanagementservice.domain.model.Release;
import org.nextples.releasemanagementservice.domain.model.ReleaseFailureReason;
import org.nextples.releasemanagementservice.domain.model.ReleaseItem;
import org.nextples.releasemanagementservice.domain.model.ReleaseStatus;
import org.nextples.releasemanagementservice.domain.model.ServiceKey;
import org.nextples.releasemanagementservice.domain.port.DeploymentRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.GitLabIntegrationPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseItemRepositoryPort;
import org.nextples.releasemanagementservice.domain.port.ReleaseRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class InitiateReleaseService {

    private final ReleaseManagementProperties properties;
    private final GitLabIntegrationPort gitLabIntegrationPort;
    private final ReleaseRepositoryPort releaseRepositoryPort;
    private final ReleaseItemRepositoryPort releaseItemRepositoryPort;
    private final DeploymentRepositoryPort deploymentRepositoryPort;
    private final ReleaseVersionGeneratorService releaseVersionGeneratorService;
    private final ReleaseFingerprintService releaseFingerprintService;
    private final Clock clock;

    @Transactional(noRollbackFor = PipelineCreationFailedException.class)
    public ReleaseAggregate initiate(String environment, String actorTelegramUserId, String chatId) {
        List<BuildManifest> manifests = new ArrayList<>();
        List<String> missingServices = new ArrayList<>();
        ActorContext actorContext = buildActorContext(actorTelegramUserId);

        for (ServiceKey serviceKey : ServiceKey.values()) {
            ReleaseManagementProperties.ServiceConfig serviceConfig =
                    properties.getServiceConfigs().get(serviceKey.getValue());
            if (serviceConfig == null) {
                missingServices.add(serviceKey.getValue());
                continue;
            }

            gitLabIntegrationPort.getLatestSuccessfulBuildManifest(
                            serviceConfig.getProjectIdOrPath(),
                            serviceConfig.getRef(),
                            serviceConfig.getJobName(),
                            serviceKey,
                            actorContext
                    )
                    .ifPresentOrElse(manifests::add, () -> missingServices.add(serviceKey.getValue()));
        }

        if (!missingServices.isEmpty()) {
            throw new BuildManifestNotFoundException(
                    "Missing latest successful build-manifest for one or more services: "
                            + String.join(", ", missingServices)
            );
        }

        Instant now = Instant.now(clock);
        String releaseVersion = releaseVersionGeneratorService.generate();
        UUID releaseId = UUID.randomUUID();
        List<ReleaseItem> releaseItems = manifests.stream()
                .map(manifest -> toReleaseItem(releaseId, manifest))
                .toList();
        String releaseFingerprint = releaseFingerprintService.generate(releaseItems);

        Release createdRelease = releaseRepositoryPort.save(Release.builder()
                .id(releaseId)
                .releaseVersion(releaseVersion)
                .releaseFingerprint(releaseFingerprint)
                .environment(environment)
                .actorTelegramUserId(actorTelegramUserId)
                .chatId(chatId)
                .status(ReleaseStatus.CREATED)
                .createdAt(now)
                .updatedAt(now)
                .items(List.of())
                .build());

        List<ReleaseItem> savedItems = releaseItemRepositoryPort.saveAll(releaseItems);

        try {
            var pipelineState = gitLabIntegrationPort.createDeployPipeline(
                    environment,
                    releaseVersion,
                    releaseFingerprint,
                    findImageRef(savedItems, ServiceKey.BACKEND),
                    findImageRef(savedItems, ServiceKey.FRONTEND),
                    findImageRef(savedItems, ServiceKey.NEURAL),
                    properties.getInfrastructure().getDeployRef(),
                    actorContext
            );

            Deployment deployment = deploymentRepositoryPort.save(Deployment.builder()
                    .id(UUID.randomUUID())
                    .releaseId(createdRelease.getId())
                    .pipelineId(pipelineState.getPipelineId())
                    .status(DeploymentStatus.REQUESTED)
                    .requestedAt(now)
                    .updatedAt(now)
                    .build());

            Release updatedRelease = releaseRepositoryPort.save(createdRelease.toBuilder()
                    .status(ReleaseStatus.DEPLOY_REQUESTED)
                    .updatedAt(now)
                    .items(savedItems)
                    .build());

            return ReleaseAggregate.builder()
                    .release(updatedRelease)
                    .deployment(deployment)
                    .build();
        } catch (PipelineCreationFailedException exception) {
            releaseRepositoryPort.save(createdRelease.toBuilder()
                    .status(ReleaseStatus.FAILED)
                    .failureReason(ReleaseFailureReason.PIPELINE_CREATION_FAILED)
                    .updatedAt(now)
                    .items(savedItems)
                    .build());
            throw exception;
        }
    }

    private ReleaseItem toReleaseItem(UUID releaseId, BuildManifest manifest) {
        return ReleaseItem.builder()
                .id(UUID.randomUUID())
                .releaseId(releaseId)
                .serviceKey(manifest.getServiceKey())
                .projectPath(manifest.getProjectPath())
                .pipelineId(manifest.getPipelineId())
                .jobId(manifest.getJobId())
                .jobName(manifest.getJobName())
                .ref(manifest.getRef())
                .sha(manifest.getSha())
                .imageRepository(manifest.getImageRepository())
                .imageTag(manifest.getImageTag())
                .imageDigest(manifest.getImageDigest())
                .imageRef(manifest.getImageRef())
                .fallbackRef(manifest.getFallbackRef())
                .builtAt(manifest.getBuiltAt())
                .build();
    }

    private String findImageRef(List<ReleaseItem> releaseItems, ServiceKey serviceKey) {
        return releaseItems.stream()
                .filter(item -> item.getServiceKey() == serviceKey)
                .findFirst()
                .map(ReleaseItem::getImageRef)
                .orElseThrow(() -> new IllegalStateException("Missing imageRef for service " + serviceKey.getValue()));
    }

    private ActorContext buildActorContext(String actorTelegramUserId) {
        return StringUtils.hasText(actorTelegramUserId) ? ActorContext.user(actorTelegramUserId) : ActorContext.system();
    }
}
