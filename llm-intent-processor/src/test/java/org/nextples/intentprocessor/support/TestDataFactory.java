package org.nextples.intentprocessor.support;

import java.time.Instant;
import java.util.List;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusManagementResponse;
import org.nextples.intentprocessor.model.SourceMode;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.nextples.intentprocessor.service.pipeline.commands.release.GetReleaseStatusCommand;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseCommand;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static ProcessingRequest processingRequest() {
        ProcessingRequest request = new ProcessingRequest();
        request.setTelegramUserId("123456");
        request.setChatId("chat-1");
        request.setMessageId("message-1");
        request.setText("Инициируй релиз в prod");
        request.setCorrelationId("corr-123");
        request.setTimestamp(Instant.parse("2026-04-15T12:00:00Z"));
        request.setSourceChannel("telegram");
        request.setChatType("private");
        return request;
    }

    public static InitiateReleaseCommand releaseCommand() {
        InitiateReleaseCommand command = new InitiateReleaseCommand();
        command.setIntent(SupportedIntent.INITIATE_RELEASE);
        command.setTelegramUserId("123456");
        command.setChatId("chat-1");
        command.setMessageId("message-1");
        command.setOriginalText("Инициируй релиз в prod");
        command.setCorrelationId("corr-123");
        command.setTimestamp(Instant.parse("2026-04-15T12:00:00Z"));
        command.setConfidence(0.95d);
        command.setTargetEnvironment("prod");
        command.setSourceMode(SourceMode.DEFAULT_BRANCHES);
        return command;
    }

    public static GetReleaseStatusCommand releaseStatusCommand() {
        GetReleaseStatusCommand command = new GetReleaseStatusCommand();
        command.setIntent(SupportedIntent.GET_RELEASE_STATUS);
        command.setTelegramUserId("123456");
        command.setChatId("chat-1");
        command.setMessageId("message-2");
        command.setOriginalText("статус релиза 2026.04.20_003");
        command.setCorrelationId("corr-status-1");
        command.setTimestamp(Instant.parse("2026-04-20T12:05:00Z"));
        command.setConfidence(0.95d);
        command.setReleaseVersion("2026.04.20_003");
        return command;
    }

    public static ReleaseStatusManagementResponse failedReleaseStatusResponse() {
        ReleaseStatusManagementResponse response = new ReleaseStatusManagementResponse();
        response.setReleaseId("bc759600-52be-49fe-951c-39931c967940");
        response.setReleaseVersion("2026.04.20_003");
        response.setEnvironment("test");
        response.setStatus("INVALID");
        response.setFailureReason("DEPLOY_FAILED");

        ReleaseStatusManagementResponse.DeploymentSummary deployment = new ReleaseStatusManagementResponse.DeploymentSummary();
        deployment.setDeploymentId("dep-1");
        deployment.setPipelineId(2118L);
        deployment.setStatus("FAILED");
        deployment.setFailureReason("DEPLOY_FAILED");
        response.setDeployment(deployment);

        ReleaseStatusManagementResponse.FailedJobSummary failedJob = new ReleaseStatusManagementResponse.FailedJobSummary();
        failedJob.setJobId(100L);
        failedJob.setJobName("deploy_test_api");
        failedJob.setStage("deploy");
        failedJob.setStatus("failed");
        failedJob.setTraceAvailable(true);
        failedJob.setTrace("manifest for image not found");
        response.setFailedJobs(List.of(failedJob));
        return response;
    }
}
