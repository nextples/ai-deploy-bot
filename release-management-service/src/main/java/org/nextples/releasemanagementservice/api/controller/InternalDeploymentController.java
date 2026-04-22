package org.nextples.releasemanagementservice.api.controller;

import org.nextples.releasemanagementservice.api.dto.request.PipelineUpdatedEventRequest;
import org.nextples.releasemanagementservice.api.dto.response.DeploymentResponse;
import org.nextples.releasemanagementservice.application.mapper.ApiMapper;
import org.nextples.releasemanagementservice.application.service.HandlePipelineUpdatedEventService;
import org.nextples.releasemanagementservice.application.service.RefreshDeploymentService;
import org.nextples.releasemanagementservice.common.constants.ApiPaths;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class InternalDeploymentController {

    private final RefreshDeploymentService refreshDeploymentService;
    private final HandlePipelineUpdatedEventService handlePipelineUpdatedEventService;
    private final ApiMapper apiMapper;

    @PostMapping(ApiPaths.INTERNAL_DEPLOYMENTS + "/{deploymentId}/refresh")
    public DeploymentResponse refresh(@PathVariable UUID deploymentId) {
        return apiMapper.toDeploymentResponse(refreshDeploymentService.refresh(deploymentId).getDeployment());
    }

    @PostMapping(ApiPaths.INTERNAL_GITLAB_EVENTS + "/pipeline-updated")
    public ResponseEntity<Void> handlePipelineUpdated(@Valid @RequestBody PipelineUpdatedEventRequest request) {
        handlePipelineUpdatedEventService.handle(apiMapper.toPipelineUpdatedEvent(request));
        return ResponseEntity.accepted().build();
    }
}
