package org.nextples.releasemanagementservice.infrastructure.client.gitlab;

import org.nextples.releasemanagementservice.common.constants.IntegrationApiPaths;
import org.nextples.releasemanagementservice.common.constants.IntegrationHeaderNames;
import org.nextples.releasemanagementservice.domain.exception.IntegrationServiceException;
import org.nextples.releasemanagementservice.domain.exception.PipelineCreationFailedException;
import org.nextples.releasemanagementservice.domain.model.ActorContext;
import org.nextples.releasemanagementservice.domain.model.BuildManifest;
import org.nextples.releasemanagementservice.domain.model.FailedJobLog;
import org.nextples.releasemanagementservice.domain.model.PipelineState;
import org.nextples.releasemanagementservice.domain.model.ServiceKey;
import org.nextples.releasemanagementservice.domain.port.GitLabIntegrationPort;
import org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto.BuildManifestResponse;
import org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto.CreateDeployPipelineRequest;
import org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto.PipelineFailureLogsResponse;
import org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto.PipelineJobLogResponse;
import org.nextples.releasemanagementservice.infrastructure.client.gitlab.dto.PipelineStatusResponse;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class GitLabIntegrationClient implements GitLabIntegrationPort {

    private static final String BUILD_MANIFEST_ARTIFACT_PATH = "build-manifest.json";

    private final RestClient restClient;

    public GitLabIntegrationClient(@Qualifier("integrationRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Optional<BuildManifest> getLatestSuccessfulBuildManifest(
            String projectIdOrPath,
            String ref,
            String jobName,
            ServiceKey serviceKey,
            ActorContext actorContext
    ) {
        try {
            BuildManifestResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(IntegrationApiPaths.BUILD_MANIFESTS_LATEST_SUCCESSFUL)
                            .queryParam("projectIdOrPath", projectIdOrPath)
                            .queryParam("ref", ref)
                            .queryParam("jobName", jobName)
                            .queryParam("artifactPath", BUILD_MANIFEST_ARTIFACT_PATH)
                            .build())
                    .headers(headers -> applyActorContext(headers, actorContext))
                    .retrieve()
                    .body(BuildManifestResponse.class);
            return Optional.ofNullable(response).map(manifest -> toBuildManifest(manifest, serviceKey));
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                return Optional.empty();
            }
            throw integrationException("Failed to fetch build manifest", exception);
        } catch (ResourceAccessException exception) {
            throw new IntegrationServiceException("Failed to reach integration service", exception.getMessage(), 502);
        }
    }

    @Override
    public PipelineState createDeployPipeline(
            String environment,
            String releaseVersion,
            String releaseFingerprint,
            String backendImageRef,
            String frontendImageRef,
            String neuralImageRef,
            String deployRef,
            ActorContext actorContext
    ) {
        CreateDeployPipelineRequest request = CreateDeployPipelineRequest.builder()
                .ref(deployRef)
                .deployEnvironment(environment)
                .releaseId(releaseVersion)
                .releaseFingerprint(releaseFingerprint)
                .backendImageRef(backendImageRef)
                .frontendImageRef(frontendImageRef)
                .neuralImageRef(neuralImageRef)
                .build();
        try {
            PipelineStatusResponse response = restClient.post()
                    .uri(IntegrationApiPaths.RELEASES_INITIATE)
                    .headers(headers -> applyActorContext(headers, actorContext))
                    .body(request)
                    .retrieve()
                    .body(PipelineStatusResponse.class);
            return toPipelineState(response);
        } catch (RestClientResponseException exception) {
            throw new PipelineCreationFailedException(exception.getResponseBodyAsString());
        } catch (ResourceAccessException exception) {
            throw new PipelineCreationFailedException(exception.getMessage());
        }
    }

    @Override
    public PipelineState getPipeline(long pipelineId, ActorContext actorContext) {
        try {
            PipelineStatusResponse response = restClient.get()
                    .uri(IntegrationApiPaths.PIPELINES + "/{pipelineId}", pipelineId)
                    .headers(headers -> applyActorContext(headers, actorContext))
                    .retrieve()
                    .body(PipelineStatusResponse.class);
            return toPipelineState(response);
        } catch (RestClientResponseException exception) {
            throw integrationException("Failed to fetch pipeline status", exception);
        } catch (ResourceAccessException exception) {
            throw new IntegrationServiceException("Failed to reach integration service", exception.getMessage(), 502);
        }
    }

    @Override
    public List<FailedJobLog> getPipelineFailureLogs(long pipelineId, ActorContext actorContext) {
        try {
            PipelineFailureLogsResponse response = restClient.get()
                    .uri(IntegrationApiPaths.PIPELINES + "/{pipelineId}/failure-logs", pipelineId)
                    .headers(headers -> applyActorContext(headers, actorContext))
                    .retrieve()
                    .body(PipelineFailureLogsResponse.class);
            if (response == null || response.getJobs() == null) {
                return List.of();
            }
            return response.getJobs().stream().map(this::toFailedJobLog).toList();
        } catch (RestClientResponseException exception) {
            throw integrationException("Failed to fetch pipeline failure logs", exception);
        } catch (ResourceAccessException exception) {
            throw new IntegrationServiceException("Failed to reach integration service", exception.getMessage(), 502);
        }
    }

    private BuildManifest toBuildManifest(BuildManifestResponse response, ServiceKey serviceKey) {
        return BuildManifest.builder()
                .serviceKey(serviceKey)
                .projectPath(response.getProjectPath())
                .pipelineId(response.getPipelineId())
                .jobId(response.getJobId())
                .jobName(response.getJobName())
                .ref(response.getRef())
                .sha(response.getSha())
                .imageRepository(response.getImageRepository())
                .imageTag(response.getImageTag())
                .imageDigest(response.getImageDigest())
                .imageRef(response.getImageRef())
                .fallbackRef(response.getFallbackRef())
                .builtAt(response.getBuiltAt())
                .build();
    }

    private PipelineState toPipelineState(PipelineStatusResponse response) {
        if (response == null) {
            throw new IntegrationServiceException("Empty response from integration service", "Response body is empty", 502);
        }
        return PipelineState.builder()
                .pipelineId(response.getPipelineId())
                .status(response.getStatus())
                .ref(response.getRef())
                .sha(response.getSha())
                .webUrl(response.getWebUrl())
                .createdAt(response.getCreatedAt())
                .updatedAt(response.getUpdatedAt())
                .finishedAt(response.getFinishedAt())
                .build();
    }

    private FailedJobLog toFailedJobLog(PipelineJobLogResponse response) {
        return FailedJobLog.builder()
                .jobId(response.getJobId())
                .jobName(response.getName())
                .stage(response.getStage())
                .status(response.getStatus())
                .allowFailure(response.isAllowFailure())
                .jobWebUrl(response.getWebUrl() != null ? URI.create(response.getWebUrl()) : null)
                .startedAt(response.getStartedAt())
                .finishedAt(response.getFinishedAt())
                .traceAvailable(response.isTraceAvailable())
                .trace(response.getTrace())
                .traceErrorMessage(response.getTraceErrorMessage())
                .build();
    }

    private IntegrationServiceException integrationException(String message, RestClientResponseException exception) {
        HttpStatusCode statusCode = exception.getStatusCode();
        return new IntegrationServiceException(message, exception.getResponseBodyAsString(), statusCode.value());
    }

    private void applyActorContext(org.springframework.http.HttpHeaders headers, ActorContext actorContext) {
        ActorContext resolvedContext = actorContext != null ? actorContext : ActorContext.system();
        headers.set(IntegrationHeaderNames.X_AUTH_MODE, resolvedContext.authMode().name());
        if (resolvedContext.hasActor()) {
            headers.set(IntegrationHeaderNames.X_ACTOR_TELEGRAM_USER_ID, resolvedContext.actorTelegramUserId());
        }
        if (resolvedContext.correlationId() != null) {
            headers.set(IntegrationHeaderNames.X_CORRELATION_ID, resolvedContext.correlationId());
        }
    }
}
