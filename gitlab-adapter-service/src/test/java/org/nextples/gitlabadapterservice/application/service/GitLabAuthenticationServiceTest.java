package org.nextples.gitlabadapterservice.application.service;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nextples.gitlabadapterservice.config.GitLabProperties;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.infrastructure.auth.GitlabAuthServiceClient;
import org.nextples.gitlabadapterservice.infrastructure.auth.dto.ResolveTokenResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GitLabAuthenticationServiceTest {

    private GitLabProperties properties;
    private GitlabAuthServiceClient authServiceClient;

    @BeforeEach
    void setUp() {
        properties = new GitLabProperties();
        properties.setSystemToken("system-token");
        properties.setSystemAuthMode(GitLabProperties.SystemAuthMode.PERSONAL_TOKEN);
        authServiceClient = mock(GitlabAuthServiceClient.class);
    }

    @Test
    void shouldResolveSystemTokenAuthentication() {
        GitLabAuthenticationService service = new GitLabAuthenticationService(properties, authServiceClient);

        var resolved = service.resolve(GitLabRequestContext.system("corr-1"), "group/project");

        assertThat(resolved.headerName()).isEqualTo("PRIVATE-TOKEN");
        assertThat(resolved.headerValue()).isEqualTo("system-token");
    }

    @Test
    void shouldResolveUserBearerAuthenticationViaAuthService() {
        ResolveTokenResponse response = new ResolveTokenResponse();
        response.setAccessToken("user-access-token");
        when(authServiceClient.resolveAccessToken("123456789", java.util.List.of("api"))).thenReturn(response);

        GitLabAuthenticationService service = new GitLabAuthenticationService(properties, authServiceClient);

        var resolved = service.resolve(GitLabRequestContext.user("123456789", "corr-1"), "group/project");

        assertThat(resolved.headerName()).isEqualTo("Authorization");
        assertThat(resolved.headerValue()).isEqualTo("Bearer user-access-token");
    }

    @Test
    void shouldResolveProjectTokenWhenConfigured() {
        properties.setSystemAuthMode(GitLabProperties.SystemAuthMode.PROJECT_TOKEN);
        properties.setProjectTokens(Map.of("group/project", "project-token"));
        GitLabAuthenticationService service = new GitLabAuthenticationService(properties, authServiceClient);

        var resolved = service.resolve(GitLabRequestContext.system("corr-1"), "group/project");

        assertThat(resolved.headerName()).isEqualTo("PRIVATE-TOKEN");
        assertThat(resolved.headerValue()).isEqualTo("project-token");
    }
}
