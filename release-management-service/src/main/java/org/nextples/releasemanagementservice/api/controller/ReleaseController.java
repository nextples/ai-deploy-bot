package org.nextples.releasemanagementservice.api.controller;

import org.nextples.releasemanagementservice.api.dto.request.InitiateReleaseRequest;
import org.nextples.releasemanagementservice.api.dto.response.DeploymentResponse;
import org.nextples.releasemanagementservice.api.dto.response.FailureLogsResponse;
import org.nextples.releasemanagementservice.api.dto.response.InitiateReleaseResponse;
import org.nextples.releasemanagementservice.api.dto.response.ReleaseResponse;
import org.nextples.releasemanagementservice.api.dto.response.ReleaseStatusResponse;
import org.nextples.releasemanagementservice.application.mapper.ApiMapper;
import org.nextples.releasemanagementservice.application.service.FailedJobLogService;
import org.nextples.releasemanagementservice.application.service.GetDeploymentService;
import org.nextples.releasemanagementservice.application.service.GetReleaseService;
import org.nextples.releasemanagementservice.application.service.GetReleaseStatusByVersionService;
import org.nextples.releasemanagementservice.application.service.InitiateReleaseService;
import org.nextples.releasemanagementservice.common.constants.ApiPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.RELEASES)
public class ReleaseController {

    private final InitiateReleaseService initiateReleaseService;
    private final GetReleaseService getReleaseService;
    private final GetDeploymentService getDeploymentService;
    private final GetReleaseStatusByVersionService getReleaseStatusByVersionService;
    private final FailedJobLogService failedJobLogService;
    private final ApiMapper apiMapper;

    @PostMapping("/initiate")
    @ResponseStatus(HttpStatus.CREATED)
    public InitiateReleaseResponse initiate(@Valid @RequestBody InitiateReleaseRequest request) {
        return apiMapper.toInitiateReleaseResponse(
                initiateReleaseService.initiate(request.getEnvironment(), request.getActorTelegramUserId(), request.getChatId())
        );
    }

    @GetMapping("/{releaseId}")
    public ReleaseResponse getById(@PathVariable UUID releaseId) {
        return apiMapper.toReleaseResponse(getReleaseService.getById(releaseId));
    }

    @GetMapping
    public List<ReleaseResponse> list(
            @RequestParam(required = false) String environment,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit
    ) {
        return apiMapper.toReleaseResponses(getReleaseService.getAll(environment, status, limit));
    }

    @GetMapping("/version/{releaseVersion}/status")
    public ReleaseStatusResponse getStatusByVersion(@PathVariable String releaseVersion) {
        return apiMapper.toReleaseStatusResponse(getReleaseStatusByVersionService.get(releaseVersion));
    }

    @GetMapping("/pipeline/{pipelineId}/status")
    public ReleaseStatusResponse getStatusByPipelineId(@PathVariable long pipelineId) {
        return apiMapper.toReleaseStatusResponse(getReleaseStatusByVersionService.getByPipelineId(pipelineId));
    }

    @GetMapping("/{releaseId}/deployment")
    public DeploymentResponse getDeployment(@PathVariable UUID releaseId) {
        return apiMapper.toDeploymentResponse(getDeploymentService.getByReleaseId(releaseId));
    }

    @GetMapping("/{releaseId}/failure-logs")
    public FailureLogsResponse getFailureLogs(@PathVariable UUID releaseId) {
        return apiMapper.toFailureLogsResponse(releaseId, failedJobLogService.getByReleaseId(releaseId));
    }
}
