package com.example.gitlabintegration.integration;

import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.common.util.GitLabHeaderNames;
import org.nextples.gitlabadapterservice.common.util.WebhookEventNames;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.nextples.gitlabadapterservice.GitlabAdapterApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(
        classes = GitlabAdapterApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class GitLabIntegrationApiIntegrationTest {

    private static final MockWebServer mockWebServer = createServer();
    private static final MockWebServer authServer = createServer();

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @org.junit.jupiter.api.AfterAll
    static void afterAll() throws IOException {
        mockWebServer.shutdown();
        authServer.shutdown();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("gitlab-adapter.gitlab.base-url", () -> mockWebServer.url("/").toString());
        registry.add("gitlab-adapter.gitlab.system-token", () -> "test-token");
        registry.add("gitlab-adapter.gitlab.infrastructure-project-id-or-path", () -> "group/infrastructure");
        registry.add("gitlab-adapter.gitlab.default-ref", () -> "master");
        registry.add("gitlab-adapter.gitlab.webhook-secret", () -> "hook-secret");
        registry.add("gitlab-adapter.gitlab.connect-timeout-ms", () -> "3000");
        registry.add("gitlab-adapter.gitlab.read-timeout-ms", () -> "10000");
        registry.add("gitlab-adapter.gitlab.system-auth-mode", () -> "PERSONAL_TOKEN");
        registry.add("gitlab-adapter.auth-service.base-url", () -> authServer.url("/").toString());
        registry.add("gitlab-adapter.auth-service.connect-timeout-ms", () -> "3000");
        registry.add("gitlab-adapter.auth-service.read-timeout-ms", () -> "10000");
    }

    @BeforeEach
    void clearRecordedRequests() throws InterruptedException {
        while (mockWebServer.takeRequest(10, TimeUnit.MILLISECONDS) != null) {
            // Drain request history so assertions in each test only see requests from that test.
        }
        while (authServer.takeRequest(10, TimeUnit.MILLISECONDS) != null) {
            // Drain auth service request history as well.
        }
    }

    @Test
    void shouldCreateReleasePipelineSuccessfully() throws Exception {
        mockWebServer.enqueue(jsonResponse(201, """
                {
                  "id": 1234,
                  "iid": 77,
                  "project_id": 99,
                  "status": "pending",
                  "ref": "master",
                  "web_url": "https://gitlab.example.local/group/infrastructure/-/pipelines/1234",
                  "created_at": "2026-04-11T12:00:00Z"
                }
                """));

        ResponseEntity<Map> response = restTemplate.postForEntity(
                url("/api/v1/gitlab/releases/initiate"),
                Map.of(
                        "deployEnvironment", "test",
                        "releaseId", "release-2026-04-11-001",
                        "releaseFingerprint", "fp-abc-001",
                        "backendImageRef", "gitlab-server-registry:5000/aniback@sha256:1",
                        "frontendImageRef", "gitlab-server-registry:5000/anifront@sha256:2",
                        "neuralImageRef", "gitlab-server-registry:5000/tiger_neural@sha256:3"
                ),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("created")).isEqualTo(true);
        assertThat(response.getBody().get("pipelineId")).isEqualTo(1234);

        RecordedRequest recordedRequest = takeRequest();
        assertThat(recordedRequest.getMethod()).isEqualTo("POST");
        assertThat(recordedRequest.getHeader(GitLabHeaderNames.PRIVATE_TOKEN)).isEqualTo("test-token");
        assertThat(recordedRequest.getPath()).isEqualTo("/api/v4/projects/group%2Finfrastructure/pipeline?ref=master");
        assertThat(recordedRequest.getBody().readUtf8()).contains("DEPLOY_ENVIRONMENT", "release-2026-04-11-001");
    }

    @Test
    void shouldCreateReleasePipelineInUserMode() throws Exception {
        authServer.enqueue(jsonResponse(200, """
                {
                  "telegramUserId": "123456789",
                  "gitlabUserId": 42,
                  "gitlabUsername": "jdoe",
                  "accessToken": "user-access-token",
                  "expiresAt": "2026-04-11T14:00:00Z",
                  "scopeRaw": "api"
                }
                """));
        mockWebServer.enqueue(jsonResponse(201, """
                {
                  "id": 1234,
                  "iid": 77,
                  "project_id": 99,
                  "status": "pending",
                  "ref": "master",
                  "web_url": "https://gitlab.example.local/group/infrastructure/-/pipelines/1234",
                  "created_at": "2026-04-11T12:00:00Z"
                }
                """));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(GitLabHeaderNames.X_ACTOR_TELEGRAM_USER_ID, "123456789");
        headers.set(GitLabHeaderNames.X_AUTH_MODE, "USER");

        ResponseEntity<Map> response = restTemplate.exchange(
                url("/api/v1/gitlab/releases/initiate"),
                HttpMethod.POST,
                new HttpEntity<>(Map.of(
                        "deployEnvironment", "test",
                        "releaseId", "release-2026-04-11-001",
                        "releaseFingerprint", "fp-abc-001",
                        "backendImageRef", "gitlab-server-registry:5000/aniback@sha256:1",
                        "frontendImageRef", "gitlab-server-registry:5000/anifront@sha256:2",
                        "neuralImageRef", "gitlab-server-registry:5000/tiger_neural@sha256:3"
                ), headers),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        RecordedRequest authRequest = authServer.takeRequest(5, TimeUnit.SECONDS);
        assertThat(authRequest.getPath()).isEqualTo("/api/v1/tokens/resolve");
        assertThat(authRequest.getBody().readUtf8()).contains("123456789");

        RecordedRequest gitlabRequest = takeRequest();
        assertThat(gitlabRequest.getHeader("Authorization")).isEqualTo("Bearer user-access-token");
        assertThat(gitlabRequest.getHeader(GitLabHeaderNames.PRIVATE_TOKEN)).isNull();
    }

    @ParameterizedTest
    @MethodSource("gitLabErrorResponses")
    void shouldMapGitLabErrorsForPipelineStatus(int gitLabStatus, HttpStatus expectedStatus, String expectedCode) {
        mockWebServer.enqueue(jsonResponse(gitLabStatus, """
                {"message":"gitlab error"}
                """));

        ResponseEntity<Map> response = restTemplate.getForEntity(url("/api/v1/gitlab/pipelines/1234"), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(expectedStatus);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("code")).isEqualTo(expectedCode);
    }

    @Test
    void shouldReturnPipelineStatus() throws Exception {
        mockWebServer.enqueue(jsonResponse(200, """
                {
                  "id": 1234,
                  "project_id": 99,
                  "status": "running",
                  "ref": "master",
                  "sha": "abc123",
                  "web_url": "https://gitlab.example.local/group/infrastructure/-/pipelines/1234",
                  "created_at": "2026-04-11T12:00:00Z",
                  "updated_at": "2026-04-11T12:01:00Z",
                  "finished_at": null
                }
                """));

        ResponseEntity<Map> response = restTemplate.getForEntity(url("/api/v1/gitlab/pipelines/1234"), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("status")).isEqualTo("running");
        assertThat(response.getBody().get("pipelineId")).isEqualTo(1234);

        RecordedRequest recordedRequest = takeRequest();
        assertThat(recordedRequest.getMethod()).isEqualTo("GET");
        assertThat(recordedRequest.getPath()).isEqualTo("/api/v4/projects/group%2Finfrastructure/pipelines/1234");
    }

    @Test
    void shouldReturnPipelineJobs() throws Exception {
        mockWebServer.enqueue(jsonResponse(200, """
                [
                  {
                    "id": 987,
                    "name": "deploy_test_api",
                    "stage": "deploy",
                    "status": "running",
                    "allow_failure": false,
                    "web_url": "https://gitlab.example.local/group/infrastructure/-/jobs/987",
                    "started_at": "2026-04-11T12:00:15Z",
                    "finished_at": null
                  }
                ]
                """));

        ResponseEntity<Map> response = restTemplate.getForEntity(url("/api/v1/gitlab/pipelines/1234/jobs"), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("pipelineId")).isEqualTo(1234);
        assertThat((Iterable<?>) response.getBody().get("jobs")).hasSize(1);

        RecordedRequest recordedRequest = takeRequest();
        assertThat(recordedRequest.getMethod()).isEqualTo("GET");
        assertThat(recordedRequest.getPath()).isEqualTo("/api/v4/projects/group%2Finfrastructure/pipelines/1234/jobs?per_page=100");
    }

    @Test
    void shouldReturnPipelineFailureLogsForFailedJobs() throws Exception {
        mockWebServer.enqueue(jsonResponse(200, """
                {
                  "id": 1234,
                  "project_id": 99,
                  "status": "failed",
                  "ref": "master"
                }
                """));
        mockWebServer.enqueue(jsonResponse(200, """
                [
                  {
                    "id": 987,
                    "name": "deploy_test_api",
                    "stage": "deploy",
                    "status": "failed",
                    "allow_failure": false,
                    "web_url": "https://gitlab.example.local/group/infrastructure/-/jobs/987",
                    "started_at": "2026-04-11T12:00:15Z",
                    "finished_at": "2026-04-11T12:02:00Z"
                  },
                  {
                    "id": 988,
                    "name": "notify",
                    "stage": "post",
                    "status": "success",
                    "allow_failure": false,
                    "web_url": "https://gitlab.example.local/group/infrastructure/-/jobs/988",
                    "started_at": "2026-04-11T12:02:01Z",
                    "finished_at": "2026-04-11T12:02:10Z"
                  }
                ]
                """));
        mockWebServer.enqueue(textResponse(200, "deployment failed: connection refused"));

        ResponseEntity<Map> response = restTemplate.getForEntity(
                url("/api/v1/gitlab/pipelines/1234/failure-logs"),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("pipelineId")).isEqualTo(1234);
        assertThat(response.getBody().get("projectId")).isEqualTo(99);
        assertThat(response.getBody().get("status")).isEqualTo("failed");

        List<Map<String, Object>> jobs = (List<Map<String, Object>>) response.getBody().get("jobs");
        assertThat(jobs).hasSize(1);
        assertThat(jobs.get(0).get("jobId")).isEqualTo(987);
        assertThat(jobs.get(0).get("traceAvailable")).isEqualTo(true);
        assertThat(jobs.get(0).get("trace")).isEqualTo("deployment failed: connection refused");

        assertThat(takeRequest().getPath()).isEqualTo("/api/v4/projects/group%2Finfrastructure/pipelines/1234");
        assertThat(takeRequest().getPath()).isEqualTo("/api/v4/projects/group%2Finfrastructure/pipelines/1234/jobs?per_page=100");
        assertThat(takeRequest().getPath()).isEqualTo("/api/v4/projects/group%2Finfrastructure/jobs/987/trace");
    }

    @Test
    void shouldIncludeAllJobsWhenRequested() throws Exception {
        mockWebServer.enqueue(jsonResponse(200, """
                {
                  "id": 1234,
                  "project_id": 99,
                  "status": "failed",
                  "ref": "master"
                }
                """));
        mockWebServer.enqueue(jsonResponse(200, """
                [
                  {
                    "id": 987,
                    "name": "deploy_test_api",
                    "stage": "deploy",
                    "status": "failed",
                    "allow_failure": false,
                    "web_url": "https://gitlab.example.local/group/custom/-/jobs/987"
                  },
                  {
                    "id": 988,
                    "name": "smoke_check",
                    "stage": "verify",
                    "status": "success",
                    "allow_failure": false,
                    "web_url": "https://gitlab.example.local/group/custom/-/jobs/988"
                  }
                ]
                """));
        mockWebServer.enqueue(textResponse(200, "failed trace"));
        mockWebServer.enqueue(textResponse(200, "success trace"));

        ResponseEntity<Map> response = restTemplate.getForEntity(
                url("/api/v1/gitlab/pipelines/1234/failure-logs?projectIdOrPath=group/custom&includeSuccessfulJobs=true"),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<Map<String, Object>> jobs = (List<Map<String, Object>>) response.getBody().get("jobs");
        assertThat(jobs).hasSize(2);
        assertThat(jobs).extracting(item -> item.get("jobId")).containsExactly(987, 988);

        assertThat(takeRequest().getPath()).isEqualTo("/api/v4/projects/group%2Fcustom/pipelines/1234");
        assertThat(takeRequest().getPath()).isEqualTo("/api/v4/projects/group%2Fcustom/pipelines/1234/jobs?per_page=100");
        assertThat(takeRequest().getPath()).isEqualTo("/api/v4/projects/group%2Fcustom/jobs/987/trace");
        assertThat(takeRequest().getPath()).isEqualTo("/api/v4/projects/group%2Fcustom/jobs/988/trace");
    }

    @Test
    void shouldReturnPipelineInfoWhenPipelineHasNoFailedJobs() {
        mockWebServer.enqueue(jsonResponse(200, """
                {
                  "id": 1234,
                  "project_id": 99,
                  "status": "success",
                  "ref": "master"
                }
                """));
        mockWebServer.enqueue(jsonResponse(200, """
                [
                  {
                    "id": 988,
                    "name": "smoke_check",
                    "stage": "verify",
                    "status": "success",
                    "allow_failure": false,
                    "web_url": "https://gitlab.example.local/group/infrastructure/-/jobs/988"
                  }
                ]
                """));

        ResponseEntity<Map> response = restTemplate.getForEntity(
                url("/api/v1/gitlab/pipelines/1234/failure-logs"),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("pipelineId")).isEqualTo(1234);
        assertThat((List<?>) response.getBody().get("jobs")).isEmpty();
    }

    @Test
    void shouldReturnPipelineInfoWhenJobsEndpointReturnsNotFound() {
        mockWebServer.enqueue(jsonResponse(200, """
                {
                  "id": 1234,
                  "project_id": 99,
                  "status": "failed",
                  "ref": "master"
                }
                """));
        mockWebServer.enqueue(jsonResponse(404, """
                {"message":"jobs not found"}
                """));

        ResponseEntity<Map> response = restTemplate.getForEntity(
                url("/api/v1/gitlab/pipelines/1234/failure-logs"),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("pipelineId")).isEqualTo(1234);
        assertThat((List<?>) response.getBody().get("jobs")).isEmpty();
    }

    @Test
    void shouldKeepResponseWhenSingleTraceRetrievalFails() {
        mockWebServer.enqueue(jsonResponse(200, """
                {
                  "id": 1234,
                  "project_id": 99,
                  "status": "failed",
                  "ref": "master"
                }
                """));
        mockWebServer.enqueue(jsonResponse(200, """
                [
                  {
                    "id": 987,
                    "name": "deploy_test_api",
                    "stage": "deploy",
                    "status": "failed",
                    "allow_failure": false,
                    "web_url": "https://gitlab.example.local/group/infrastructure/-/jobs/987"
                  },
                  {
                    "id": 988,
                    "name": "deploy_test_frontend",
                    "stage": "deploy",
                    "status": "failed",
                    "allow_failure": false,
                    "web_url": "https://gitlab.example.local/group/infrastructure/-/jobs/988"
                  }
                ]
                """));
        mockWebServer.enqueue(textResponse(200, "backend trace"));
        mockWebServer.enqueue(jsonResponse(500, """
                {"message":"trace unavailable"}
                """));

        ResponseEntity<Map> response = restTemplate.getForEntity(
                url("/api/v1/gitlab/pipelines/1234/failure-logs"),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<Map<String, Object>> jobs = (List<Map<String, Object>>) response.getBody().get("jobs");
        assertThat(jobs).hasSize(2);
        assertThat(jobs.get(0).get("traceAvailable")).isEqualTo(true);
        assertThat(jobs.get(0).get("trace")).isEqualTo("backend trace");
        assertThat(jobs.get(1).get("traceAvailable")).isEqualTo(false);
        assertThat(jobs.get(1).get("trace")).isNull();
        assertThat(jobs.get(1).get("traceErrorMessage")).asString().contains("JOB_TRACE_RETRIEVAL_FAILED");
    }

    @Test
    void shouldMapPipelineNotFoundForFailureLogs() {
        mockWebServer.enqueue(jsonResponse(404, """
                {"message":"pipeline not found"}
                """));

        ResponseEntity<Map> response = restTemplate.getForEntity(
                url("/api/v1/gitlab/pipelines/1234/failure-logs"),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("code")).isEqualTo(ErrorCodes.GITLAB_RESOURCE_NOT_FOUND);
    }

    @Test
    void shouldAcceptPipelineWebhookAndLogNormalizedEvent(CapturedOutput output) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(GitLabHeaderNames.X_GITLAB_EVENT, WebhookEventNames.PIPELINE_HOOK);
        headers.set(GitLabHeaderNames.X_GITLAB_TOKEN, "hook-secret");

        ResponseEntity<Void> response = restTemplate.exchange(
                url("/api/v1/gitlab/webhooks/pipeline"),
                HttpMethod.POST,
                new HttpEntity<>("""
                        {
                          "object_kind": "pipeline",
                          "project_id": 99,
                          "object_attributes": {
                            "id": 1234,
                            "status": "success",
                            "ref": "master",
                            "sha": "abc123",
                            "created_at": "2026-04-11 12:00:00 UTC",
                            "finished_at": "2026-04-11 12:05:00 UTC"
                          }
                        }
                        """, headers),
                Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(output.getOut()).contains("Normalized pipeline webhook event received");
    }

    @Test
    void shouldRejectInvalidWebhookSecret() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(GitLabHeaderNames.X_GITLAB_EVENT, WebhookEventNames.PIPELINE_HOOK);
        headers.set(GitLabHeaderNames.X_GITLAB_TOKEN, "wrong");

        ResponseEntity<Map> response = restTemplate.exchange(
                url("/api/v1/gitlab/webhooks/pipeline"),
                HttpMethod.POST,
                new HttpEntity<>("""
                        {"object_kind":"pipeline","project_id":99,"object_attributes":{"id":1234}}
                        """, headers),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("code")).isEqualTo(ErrorCodes.WEBHOOK_VALIDATION_FAILED);
    }

    @Test
    void shouldRejectUnsupportedWebhookEventType() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(GitLabHeaderNames.X_GITLAB_EVENT, "Push Hook");
        headers.set(GitLabHeaderNames.X_GITLAB_TOKEN, "hook-secret");

        ResponseEntity<Map> response = restTemplate.exchange(
                url("/api/v1/gitlab/webhooks/pipeline"),
                HttpMethod.POST,
                new HttpEntity<>("""
                        {"object_kind":"pipeline","project_id":99,"object_attributes":{"id":1234}}
                        """, headers),
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("code")).isEqualTo(ErrorCodes.WEBHOOK_VALIDATION_FAILED);
    }

    private static Stream<Arguments> gitLabErrorResponses() {
        return Stream.of(
                Arguments.of(400, HttpStatus.BAD_REQUEST, ErrorCodes.BAD_REQUEST_TO_GITLAB),
                Arguments.of(401, HttpStatus.UNAUTHORIZED, ErrorCodes.GITLAB_UNAUTHORIZED),
                Arguments.of(403, HttpStatus.FORBIDDEN, ErrorCodes.GITLAB_FORBIDDEN),
                Arguments.of(404, HttpStatus.NOT_FOUND, ErrorCodes.GITLAB_RESOURCE_NOT_FOUND),
                Arguments.of(500, HttpStatus.BAD_GATEWAY, ErrorCodes.GITLAB_SERVER_ERROR)
        );
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private static MockResponse jsonResponse(int status, String body) {
        return new MockResponse()
                .setResponseCode(status)
                .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(body);
    }

    private static MockResponse textResponse(int status, String body) {
        return new MockResponse()
                .setResponseCode(status)
                .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE)
                .setBody(body);
    }

    private static RecordedRequest takeRequest() throws InterruptedException {
        return mockWebServer.takeRequest(5, TimeUnit.SECONDS);
    }

    private static MockWebServer createServer() {
        try {
            MockWebServer server = new MockWebServer();
            server.start();
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to start MockWebServer", exception);
        }
    }
}
