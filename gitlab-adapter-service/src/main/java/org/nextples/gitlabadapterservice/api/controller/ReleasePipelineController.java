package org.nextples.gitlabadapterservice.api.controller;

import org.nextples.gitlabadapterservice.api.dto.request.InitiateReleaseRequest;
import org.nextples.gitlabadapterservice.api.dto.response.BuildManifestResponse;
import org.nextples.gitlabadapterservice.api.dto.response.InitiateReleaseResponse;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineFailureLogsResponse;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineJobsResponse;
import org.nextples.gitlabadapterservice.api.dto.response.PipelineStatusResponse;
import org.nextples.gitlabadapterservice.application.mapper.ApiMapper;
import org.nextples.gitlabadapterservice.application.service.GitLabRequestContextFactory;
import org.nextples.gitlabadapterservice.application.service.GetLatestSuccessfulBuildManifestService;
import org.nextples.gitlabadapterservice.application.service.GetPipelineFailureLogsService;
import org.nextples.gitlabadapterservice.application.service.GetPipelineJobsService;
import org.nextples.gitlabadapterservice.application.service.GetPipelineStatusService;
import org.nextples.gitlabadapterservice.application.service.InitiateReleasePipelineService;
import org.nextples.gitlabadapterservice.common.util.ApiPaths;
import org.nextples.gitlabadapterservice.common.util.GitLabHeaderNames;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.API_BASE)
public class ReleasePipelineController {
    private final InitiateReleasePipelineService initiateReleasePipelineService;
    private final GetLatestSuccessfulBuildManifestService getLatestSuccessfulBuildManifestService;
    private final GetPipelineStatusService getPipelineStatusService;
    private final GetPipelineJobsService getPipelineJobsService;
    private final GetPipelineFailureLogsService getPipelineFailureLogsService;
    private final GitLabRequestContextFactory gitLabRequestContextFactory;
    private final ApiMapper apiMapper;

    @PostMapping("/releases/initiate")
    public ResponseEntity<InitiateReleaseResponse> initiateRelease(
            @Valid @RequestBody InitiateReleaseRequest request,
            @RequestHeader(name = GitLabHeaderNames.X_ACTOR_TELEGRAM_USER_ID, required = false) String actorTelegramUserId,
            @RequestHeader(name = GitLabHeaderNames.X_AUTH_MODE, required = false) String authMode,
            @RequestHeader(name = GitLabHeaderNames.X_CORRELATION_ID, required = false) String correlationId
    ) {
        InitiateReleaseResponse response = apiMapper.toInitiateReleaseResponse(
                initiateReleasePipelineService.initiate(
                        apiMapper.toCommand(
                                request,
                                gitLabRequestContextFactory.create(authMode, actorTelegramUserId, correlationId)
                        )
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/build-manifests/latest-successful")
    public BuildManifestResponse getLatestSuccessfulBuildManifest(
            @RequestParam String projectIdOrPath,
            @RequestParam String ref,
            @RequestParam String jobName,
            @RequestParam(defaultValue = "build-manifest.json") String artifactPath,
            @RequestHeader(name = GitLabHeaderNames.X_ACTOR_TELEGRAM_USER_ID, required = false) String actorTelegramUserId,
            @RequestHeader(name = GitLabHeaderNames.X_AUTH_MODE, required = false) String authMode,
            @RequestHeader(name = GitLabHeaderNames.X_CORRELATION_ID, required = false) String correlationId
    ) {
        return apiMapper.toBuildManifestResponse(
                getLatestSuccessfulBuildManifestService.get(
                        projectIdOrPath,
                        ref,
                        jobName,
                        artifactPath,
                        gitLabRequestContextFactory.create(authMode, actorTelegramUserId, correlationId)
                )
        );
    }

    @GetMapping("/pipelines/{pipelineId}")
    public PipelineStatusResponse getPipelineStatus(
            @PathVariable long pipelineId,
            @RequestHeader(name = GitLabHeaderNames.X_ACTOR_TELEGRAM_USER_ID, required = false) String actorTelegramUserId,
            @RequestHeader(name = GitLabHeaderNames.X_AUTH_MODE, required = false) String authMode,
            @RequestHeader(name = GitLabHeaderNames.X_CORRELATION_ID, required = false) String correlationId
    ) {
        return apiMapper.toPipelineStatusResponse(
                getPipelineStatusService.getById(
                        pipelineId,
                        gitLabRequestContextFactory.create(authMode, actorTelegramUserId, correlationId)
                )
        );
    }

    @GetMapping("/pipelines/{pipelineId}/jobs")
    public PipelineJobsResponse getPipelineJobs(
            @PathVariable long pipelineId,
            @RequestHeader(name = GitLabHeaderNames.X_ACTOR_TELEGRAM_USER_ID, required = false) String actorTelegramUserId,
            @RequestHeader(name = GitLabHeaderNames.X_AUTH_MODE, required = false) String authMode,
            @RequestHeader(name = GitLabHeaderNames.X_CORRELATION_ID, required = false) String correlationId
    ) {
        return apiMapper.toPipelineJobsResponse(
                pipelineId,
                getPipelineJobsService.getByPipelineId(
                        pipelineId,
                        gitLabRequestContextFactory.create(authMode, actorTelegramUserId, correlationId)
                )
        );
    }

    @GetMapping("/pipelines/{pipelineId}/failure-logs")
    public PipelineFailureLogsResponse getPipelineFailureLogs(
            @PathVariable @Positive long pipelineId,
            @RequestParam(required = false) String projectIdOrPath,
            @RequestParam(defaultValue = "false") boolean includeSuccessfulJobs,
            @RequestHeader(name = GitLabHeaderNames.X_ACTOR_TELEGRAM_USER_ID, required = false) String actorTelegramUserId,
            @RequestHeader(name = GitLabHeaderNames.X_AUTH_MODE, required = false) String authMode,
            @RequestHeader(name = GitLabHeaderNames.X_CORRELATION_ID, required = false) String correlationId
    ) {
        return apiMapper.toPipelineFailureLogsResponse(
                getPipelineFailureLogsService.getByPipelineId(
                        pipelineId,
                        projectIdOrPath,
                        includeSuccessfulJobs,
                        gitLabRequestContextFactory.create(authMode, actorTelegramUserId, correlationId)
                )
        );
    }
}
