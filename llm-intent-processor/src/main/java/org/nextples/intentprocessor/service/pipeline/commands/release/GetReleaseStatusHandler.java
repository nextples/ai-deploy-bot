package org.nextples.intentprocessor.service.pipeline.commands.release;

import an.awesome.pipelinr.Command;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.integration.releasemanagement.ReleaseManagementClientException;
import org.nextples.intentprocessor.integration.releasemanagement.ReleaseManagementServiceClient;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusClientResult;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusManagementResponse;
import org.nextples.intentprocessor.service.llm.ReleaseFailureAnalysisService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
public class GetReleaseStatusHandler implements Command.Handler<GetReleaseStatusCommand, ProcessingResponse> {

    private final ReleaseManagementServiceClient releaseManagementServiceClient;
    private final ReleaseFailureAnalysisService releaseFailureAnalysisService;

    @Override
    public ProcessingResponse handle(GetReleaseStatusCommand command) {
        try {
            ReleaseStatusClientResult result = releaseManagementServiceClient.getReleaseStatus(command);
            return switch (result.getOutcome()) {
                case SUCCESS -> ProcessingResponse.executed(
                        command.getCommandType(),
                        command.getCorrelationId(),
                        buildMessage(result.getReleaseStatus()),
                        buildMetadata(result.getReleaseStatus())
                );
                case USER_ACTION_REQUIRED -> ProcessingResponse.userActionRequired(
                        command.getCommandType(),
                        command.getCorrelationId(),
                        result.getMessage(),
                        result.getPayload()
                );
                case FAILURE -> ProcessingResponse.failed(
                        command.getCommandType(),
                        command.getCorrelationId(),
                        result.getMessage(),
                        result.getPayload()
                );
            };
        } catch (ReleaseManagementClientException exception) {
            log.error(LogMessageCatalog.RELEASE_STATUS_LOOKUP_FAILED, command.getCorrelationId(), exception);
            Map<String, Object> metadata = new LinkedHashMap<>(exception.getMetadata());
            metadata.put("commandType", command.getCommandType());
            return ProcessingResponse.failed(
                    command.getCommandType(),
                    command.getCorrelationId(),
                    BotMessageCatalog.RELEASE_STATUS_FETCH_FAILED,
                    metadata
            );
        }
    }

    private Map<String, Object> buildMetadata(ReleaseStatusManagementResponse status) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("releaseVersion", status.getReleaseVersion());
        metadata.put("releaseId", status.getReleaseId());
        metadata.put("environment", status.getEnvironment());
        metadata.put("status", status.getStatus());
        if (status.getDeployment() != null) {
            metadata.put("pipelineId", status.getDeployment().getPipelineId());
            metadata.put("deploymentId", status.getDeployment().getDeploymentId());
            metadata.put("status", status.getDeployment().getStatus());
        }
        return metadata;
    }

    private String buildMessage(ReleaseStatusManagementResponse status) {
        StringBuilder builder = new StringBuilder(
                BotMessageCatalog.releaseStatusMessage(status.getReleaseVersion(), humanizeStatus(status))
        );

        if (status.getDeployment() != null && status.getDeployment().getPipelineId() != null) {
            builder.append(BotMessageCatalog.pipelineMessage(status.getDeployment().getPipelineId()));
        }

        if (isFailed(status)) {
            String failedJobs = failedJobs(status).stream()
                    .map(ReleaseStatusManagementResponse.FailedJobSummary::getJobName)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining(", "));
            if (StringUtils.hasText(failedJobs)) {
                builder.append(BotMessageCatalog.failedJobsMessage(failedJobs));
            }

            var analysis = releaseFailureAnalysisService.analyze(status);
            if (StringUtils.hasText(analysis.getSummary())) {
                builder.append(BotMessageCatalog.probableCauseMessage(analysis.getSummary()));
            }
        }

        return builder.toString();
    }

    private boolean isFailed(ReleaseStatusManagementResponse status) {
        String releaseStatus = status.getStatus();
        String deploymentStatus = status.getDeployment() != null ? status.getDeployment().getStatus() : null;
        return "FAILED".equalsIgnoreCase(releaseStatus)
                || "INVALID".equalsIgnoreCase(releaseStatus)
                || "FAILED".equalsIgnoreCase(deploymentStatus);
    }

    private String humanizeStatus(ReleaseStatusManagementResponse status) {
        String deploymentStatus = status.getDeployment() != null ? status.getDeployment().getStatus() : null;
        String effectiveStatus = StringUtils.hasText(deploymentStatus) ? deploymentStatus : status.getStatus();
        if (effectiveStatus == null) {
            return BotMessageCatalog.RELEASE_STATUS_UNKNOWN;
        }
        return switch (effectiveStatus.toUpperCase()) {
            case "REQUESTED" -> BotMessageCatalog.RELEASE_STATUS_REQUESTED;
            case "IN_PROGRESS", "DEPLOY_IN_PROGRESS" -> BotMessageCatalog.RELEASE_STATUS_IN_PROGRESS;
            case "SUCCEEDED", "DEPLOYED" -> BotMessageCatalog.RELEASE_STATUS_SUCCEEDED;
            case "FAILED", "INVALID" -> BotMessageCatalog.RELEASE_STATUS_FAILED;
            case "DEPLOY_REQUESTED" -> BotMessageCatalog.RELEASE_STATUS_PIPELINE_CREATED;
            default -> BotMessageCatalog.currentStatusMessage(effectiveStatus);
        };
    }

    private java.util.List<ReleaseStatusManagementResponse.FailedJobSummary> failedJobs(
            ReleaseStatusManagementResponse status
    ) {
        return status.getFailedJobs() != null ? status.getFailedJobs() : Collections.emptyList();
    }
}
