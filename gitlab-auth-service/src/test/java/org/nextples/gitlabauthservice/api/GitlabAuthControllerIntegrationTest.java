package org.nextples.gitlabauthservice.api;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nextples.gitlabauthservice.GitlabAuthServiceApplication;
import org.nextples.gitlabauthservice.infrastructure.persistence.repository.GitlabAccountLinkJpaRepository;
import org.nextples.gitlabauthservice.infrastructure.persistence.repository.GitlabLinkRequestJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = GitlabAuthServiceApplication.class)
@AutoConfigureMockMvc
class GitlabAuthControllerIntegrationTest {

    private static final MockWebServer gitlabServer = createServer();
    private static final String ENCRYPTION_KEY = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GitlabLinkRequestJpaRepository linkRequestRepository;

    @Autowired
    private GitlabAccountLinkJpaRepository accountLinkRepository;

    @AfterAll
    static void shutdown() throws IOException {
        gitlabServer.shutdown();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:gitlabauth;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("gitlab-auth.external-base-url", () -> "http://localhost:8082");
        registry.add("gitlab-auth.oauth.gitlab-base-url", () -> gitlabServer.url("/").toString());
        registry.add("gitlab-auth.oauth.client-id", () -> "client-id");
        registry.add("gitlab-auth.oauth.client-secret", () -> "client-secret");
        registry.add("gitlab-auth.oauth.redirect-uri", () -> "http://localhost:8082/api/v1/oauth/callback");
        registry.add("gitlab-auth.crypto.encryption-key", () -> ENCRYPTION_KEY);
    }

    @BeforeEach
    void cleanState() throws InterruptedException {
        accountLinkRepository.deleteAll();
        linkRequestRepository.deleteAll();
        while (gitlabServer.takeRequest(10, TimeUnit.MILLISECONDS) != null) {
            // clear recorded requests
        }
    }

    @Test
    void shouldCreateLinkRequestAndRedirectToGitlab() throws Exception {
        String response = mockMvc.perform(post("/api/v1/links/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"telegramUserId":"123456789"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.telegramUserId").value("123456789"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String linkToken = linkRequestRepository.findAll().getFirst().getLinkToken();

        mockMvc.perform(get("/api/v1/oauth/start").param("token", linkToken))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/oauth/authorize")));

        assertThat(response).contains("\"status\":\"CREATED\"");
    }

    @Test
    void shouldHandleCallbackAndPersistLink() throws Exception {
        mockMvc.perform(post("/api/v1/links/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"telegramUserId":"123456789"}
                                """))
                .andExpect(status().isCreated());

        var linkRequest = linkRequestRepository.findAll().getFirst();

        gitlabServer.enqueue(jsonResponse("""
                {
                  "access_token": "access-token",
                  "refresh_token": "refresh-token",
                  "expires_in": 7200,
                  "created_at": 1776160800,
                  "scope": "read_user api"
                }
                """));
        gitlabServer.enqueue(jsonResponse("""
                {
                  "id": 42,
                  "username": "jdoe",
                  "name": "John Doe"
                }
                """));

        mockMvc.perform(get("/api/v1/oauth/callback")
                        .param("state", linkRequest.getState())
                        .param("code", "oauth-code"))
                .andExpect(status().isOk());

        assertThat(accountLinkRepository.findByTelegramUserId("123456789")).isPresent();
        RecordedRequest tokenRequest = gitlabServer.takeRequest(5, TimeUnit.SECONDS);
        assertThat(tokenRequest.getPath()).isEqualTo("/oauth/token");
        RecordedRequest userRequest = gitlabServer.takeRequest(5, TimeUnit.SECONDS);
        assertThat(userRequest.getPath()).isEqualTo("/api/v4/user");
        assertThat(userRequest.getHeader("Authorization")).isEqualTo("Bearer access-token");
    }

    @Test
    void shouldResolveLinkedToken() throws Exception {
        shouldHandleCallbackAndPersistLink();

        mockMvc.perform(post("/api/v1/tokens/resolve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"telegramUserId":"123456789","requiredScopes":["api"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gitlabUserId").value(42))
                .andExpect(jsonPath("$.accessToken").value("access-token"));
    }

    private static MockResponse jsonResponse(String body) {
        return new MockResponse()
                .addHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .setBody(body);
    }

    private static MockWebServer createServer() {
        try {
            MockWebServer server = new MockWebServer();
            server.start();
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
