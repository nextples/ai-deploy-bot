package org.nextples.intentprocessor.integration.releasemanagement;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.config.IntentProcessorProperties;
import org.nextples.intentprocessor.config.ReleaseManagementClientProperties;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientOutcome;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientResult;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusClientResult;
import org.nextples.intentprocessor.support.TestDataFactory;

class HttpReleaseManagementServiceClientTest {

    private HttpServer server;
    private ReleaseManagementClientProperties clientProperties;
    private IntentProcessorProperties intentProcessorProperties;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.start();

        clientProperties = new ReleaseManagementClientProperties();
        clientProperties.setBaseUrl("http://localhost:" + server.getAddress().getPort());
        clientProperties.setInitiatePath("/api/v1/releases/initiate");
        clientProperties.setStatusByVersionPath("/api/v1/releases/version/{releaseVersion}/status");
        clientProperties.setStatusByPipelinePath("/api/v1/releases/pipeline/{pipelineId}/status");

        intentProcessorProperties = new IntentProcessorProperties();
        objectMapper = new ObjectMapper();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void shouldMapDownstreamFailureToFriendlyFailureMessage() {
        server.createContext("/api/v1/releases/initiate", exchange -> respond(
                exchange,
                502,
                "{\"code\":\"PIPELINE_CREATION_FAILED\",\"message\":\"Failed to create deploy pipeline\",\"details\":\"gitlab error\"}"
        ));
        HttpReleaseManagementServiceClient client = new HttpReleaseManagementServiceClient(
                clientProperties,
                intentProcessorProperties,
                objectMapper
        );

        ReleaseManagementClientResult result = client.initiateRelease(TestDataFactory.releaseCommand());

        assertThat(result.getOutcome()).isEqualTo(ReleaseManagementClientOutcome.FAILURE);
        assertThat(result.getMessage()).isEqualTo("Не удалось запустить релиз. Попробуйте чуть позже.");
        assertThat(result.getPayload()).containsEntry("errorCode", "PIPELINE_CREATION_FAILED");
    }

    @Test
    void shouldMapActionRequiredErrorToFriendlyMessage() {
        server.createContext("/api/v1/releases/initiate", exchange -> respond(
                exchange,
                403,
                "{\"code\":\"GITLAB_ACCOUNT_LINK_REQUIRED\",\"message\":\"Link GitLab account first\",\"details\":\"missing link\"}"
        ));
        HttpReleaseManagementServiceClient client = new HttpReleaseManagementServiceClient(
                clientProperties,
                intentProcessorProperties,
                objectMapper
        );

        ReleaseManagementClientResult result = client.initiateRelease(TestDataFactory.releaseCommand());

        assertThat(result.getOutcome()).isEqualTo(ReleaseManagementClientOutcome.USER_ACTION_REQUIRED);
        assertThat(result.getMessage()).isEqualTo(
                "Перед этим нужно привязать GitLab. Используйте /link_gitlab, затем повторите команду."
        );
    }

    @Test
    void shouldLoadReleaseStatusByVersion() {
        server.createContext("/api/v1/releases/version/2026.04.20_003/status", exchange -> respond(
                exchange,
                200,
                """
                {
                  "releaseId":"bc759600-52be-49fe-951c-39931c967940",
                  "releaseVersion":"2026.04.20_003",
                  "environment":"test",
                  "status":"INVALID",
                  "failureReason":"DEPLOY_FAILED",
                  "deployment":{"deploymentId":"dep-1","pipelineId":2118,"status":"FAILED","failureReason":"DEPLOY_FAILED"},
                  "failedJobs":[{"jobId":100,"jobName":"deploy_test_api","stage":"deploy","status":"failed","traceAvailable":true,"trace":"manifest for image not found"}]
                }
                """
        ));
        HttpReleaseManagementServiceClient client = new HttpReleaseManagementServiceClient(
                clientProperties,
                intentProcessorProperties,
                objectMapper
        );

        ReleaseStatusClientResult result = client.getReleaseStatus(TestDataFactory.releaseStatusCommand());

        assertThat(result.getOutcome()).isEqualTo(ReleaseManagementClientOutcome.SUCCESS);
        assertThat(result.getReleaseStatus().getReleaseVersion()).isEqualTo("2026.04.20_003");
        assertThat(result.getReleaseStatus().getDeployment().getPipelineId()).isEqualTo(2118L);
    }

    @Test
    void shouldLoadReleaseStatusByPipelineId() {
        server.createContext("/api/v1/releases/pipeline/2118/status", exchange -> respond(
                exchange,
                200,
                """
                {
                  "releaseId":"bc759600-52be-49fe-951c-39931c967940",
                  "releaseVersion":"2026.04.20_003",
                  "environment":"test",
                  "status":"DEPLOY_REQUESTED",
                  "deployment":{"deploymentId":"dep-1","pipelineId":2118,"status":"REQUESTED"}
                }
                """
        ));
        HttpReleaseManagementServiceClient client = new HttpReleaseManagementServiceClient(
                clientProperties,
                intentProcessorProperties,
                objectMapper
        );

        var command = TestDataFactory.releaseStatusCommand();
        command.setReleaseVersion(null);
        command.setPipelineId(2118L);
        ReleaseStatusClientResult result = client.getReleaseStatus(command);

        assertThat(result.getOutcome()).isEqualTo(ReleaseManagementClientOutcome.SUCCESS);
        assertThat(result.getReleaseStatus().getDeployment().getPipelineId()).isEqualTo(2118L);
    }

    @Test
    void shouldUseExtendedDefaultReadTimeoutForReleaseInitiation() {
        assertThat(clientProperties.getReadTimeoutMs()).isEqualTo(60000);
    }

    private void respond(HttpExchange exchange, int status, String body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        byte[] responseBytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, responseBytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }
}
