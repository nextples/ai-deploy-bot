package org.nextples.releasemanagementservice.infrastructure.client.gitlab;

import org.nextples.releasemanagementservice.domain.model.ActorContext;
import org.nextples.releasemanagementservice.domain.model.ServiceKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.GET;
import static org.hamcrest.Matchers.containsString;

class GitLabIntegrationClientTest {

    private MockRestServiceServer server;
    private GitLabIntegrationClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://integration-service");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new GitLabIntegrationClient(builder.build());
    }

    @Test
    void shouldMapLatestSuccessfulBuildManifestResponseToDomainModel() {
        server.expect(requestTo(containsString("/api/v1/gitlab/build-manifests/latest-successful")))
                .andExpect(method(GET))
                .andExpect(queryParam("projectIdOrPath", "group/backend"))
                .andExpect(queryParam("ref", "master"))
                .andExpect(queryParam("jobName", "build-image"))
                .andExpect(queryParam("artifactPath", "build-manifest.json"))
                .andExpect(header("X-Auth-Mode", "USER"))
                .andExpect(header("X-Actor-Telegram-User-Id", "123456789"))
                .andRespond(withSuccess("""
                        {
                          "service": "backend",
                          "project_path": "group/backend",
                          "pipeline_id": 100,
                          "job_id": 200,
                          "job_name": "build-image",
                          "ref": "master",
                          "sha": "abc123",
                          "image_repository": "registry/backend",
                          "image_tag": "latest",
                          "image_digest": "sha256:111",
                          "image_ref": "registry/backend@sha256:111",
                          "fallback_ref": "registry/backend:latest",
                          "built_at": "2026-04-13T10:15:30Z"
                        }
                        """, MediaType.APPLICATION_JSON));

        var manifest = client.getLatestSuccessfulBuildManifest(
                "group/backend",
                "master",
                "build-image",
                ServiceKey.BACKEND,
                ActorContext.user("123456789")
        );

        assertThat(manifest).isPresent();
        assertThat(manifest.get().getServiceKey()).isEqualTo(ServiceKey.BACKEND);
        assertThat(manifest.get().getPipelineId()).isEqualTo(100L);
        assertThat(manifest.get().getImageRef()).isEqualTo("registry/backend@sha256:111");
    }

    @Test
    void shouldMapFailureLogsResponseToDomainModel() {
        server.expect(requestTo("http://integration-service/api/v1/gitlab/pipelines/1234/failure-logs"))
                .andExpect(method(GET))
                .andExpect(header("X-Auth-Mode", "SYSTEM"))
                .andRespond(withSuccess("""
                        {
                          "pipelineId": 1234,
                          "status": "failed",
                          "jobs": [
                            {
                              "jobId": 1,
                              "name": "deploy",
                              "stage": "deploy",
                              "status": "failed",
                              "allowFailure": false,
                              "webUrl": "https://gitlab.example/jobs/1",
                              "traceAvailable": true,
                              "trace": "boom"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        var logs = client.getPipelineFailureLogs(1234L, ActorContext.system());

        assertThat(logs).hasSize(1);
        assertThat(logs.getFirst().getJobId()).isEqualTo(1L);
        assertThat(logs.getFirst().getJobWebUrl().toString()).isEqualTo("https://gitlab.example/jobs/1");
        assertThat(logs.getFirst().getTrace()).isEqualTo("boom");
    }
}
