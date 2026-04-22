package org.nextples.gitlabauthservice.application.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nextples.gitlabauthservice.common.util.ErrorCodes;
import org.nextples.gitlabauthservice.config.GitlabAuthProperties;
import org.nextples.gitlabauthservice.domain.exception.AuthServiceException;
import org.nextples.gitlabauthservice.domain.exception.OAuthClientException;
import org.nextples.gitlabauthservice.domain.model.GitlabAccountLink;
import org.nextples.gitlabauthservice.domain.model.GitlabOAuthTokenBundle;
import org.nextples.gitlabauthservice.domain.model.LinkStatus;
import org.nextples.gitlabauthservice.infrastructure.crypto.TokenCryptoException;
import org.nextples.gitlabauthservice.infrastructure.oauth.GitlabOAuthClient;
import org.nextples.gitlabauthservice.infrastructure.oauth.GitlabUserClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GitlabAuthFacadeTest {

    private GitlabLinkRequestService linkRequestService;
    private GitlabAccountLinkService accountLinkService;
    private GitlabOAuthClient gitlabOAuthClient;
    private GitlabUserClient gitlabUserClient;
    private GitlabAuthProperties properties;
    private Clock clock;

    @BeforeEach
    void setUp() {
        linkRequestService = mock(GitlabLinkRequestService.class);
        accountLinkService = mock(GitlabAccountLinkService.class);
        gitlabOAuthClient = mock(GitlabOAuthClient.class);
        gitlabUserClient = mock(GitlabUserClient.class);
        properties = new GitlabAuthProperties();
        properties.getOauth().setRefreshBeforeSeconds(300);
        clock = Clock.fixed(Instant.parse("2026-04-14T10:00:00Z"), ZoneOffset.UTC);
    }

    @Test
    void shouldResolveValidTokenWithoutRefresh() {
        GitlabAuthFacade facade = facade();
        GitlabAccountLink link = activeLink(Instant.parse("2026-04-14T11:00:00Z"), Set.of("api", "read_user"));
        when(accountLinkService.findByTelegramUserId("123")).thenReturn(Optional.of(link));

        var resolved = facade.resolveAccessToken("123", List.of("api"));

        assertThat(resolved.accessToken()).isEqualTo("access-token");
        assertThat(resolved.gitlabUsername()).isEqualTo("jdoe");
    }

    @Test
    void shouldRefreshExpiredToken() {
        GitlabAuthFacade facade = facade();
        GitlabAccountLink expiredLink = activeLink(Instant.parse("2026-04-14T10:03:00Z"), Set.of("api", "read_user"));
        GitlabAccountLink refreshedLink = new GitlabAccountLink(
                expiredLink.id(),
                expiredLink.telegramUserId(),
                expiredLink.gitlabUserId(),
                expiredLink.gitlabUsername(),
                LinkStatus.ACTIVE,
                "new-access-token",
                "new-refresh-token",
                "api read_user",
                Set.of("api", "read_user"),
                Instant.parse("2026-04-14T12:00:00Z"),
                expiredLink.linkedAt(),
                Instant.parse("2026-04-14T10:00:00Z"),
                Instant.parse("2026-04-14T10:00:00Z"),
                null,
                null,
                null
        );

        when(accountLinkService.findByTelegramUserId("123")).thenReturn(Optional.of(expiredLink));
        when(gitlabOAuthClient.refresh("refresh-token")).thenReturn(new GitlabOAuthTokenBundle(
                "new-access-token",
                "new-refresh-token",
                "api read_user",
                Set.of("api", "read_user"),
                Instant.parse("2026-04-14T12:00:00Z")
        ));
        when(accountLinkService.save(any())).thenReturn(refreshedLink);

        var resolved = facade.resolveAccessToken("123", List.of("api"));

        assertThat(resolved.accessToken()).isEqualTo("new-access-token");
        verify(accountLinkService).save(any());
    }

    @Test
    void shouldFailWhenRefreshFailsAndMarkLinkForReauth() {
        GitlabAuthFacade facade = facade();
        GitlabAccountLink expiredLink = activeLink(Instant.parse("2026-04-14T10:03:00Z"), Set.of("api"));

        when(accountLinkService.findByTelegramUserId("123")).thenReturn(Optional.of(expiredLink));
        when(gitlabOAuthClient.refresh("refresh-token")).thenThrow(new OAuthClientException("refresh failed"));
        when(accountLinkService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertThatThrownBy(() -> facade.resolveAccessToken("123", List.of("api")))
                .isInstanceOf(AuthServiceException.class)
                .hasMessageContaining("Failed to refresh");
    }

    @Test
    void shouldRejectInsufficientScopes() {
        GitlabAuthFacade facade = facade();
        when(accountLinkService.findByTelegramUserId("123"))
                .thenReturn(Optional.of(activeLink(Instant.parse("2026-04-14T11:00:00Z"), Set.of("read_user"))));

        assertThatThrownBy(() -> facade.resolveAccessToken("123", List.of("api")))
                .isInstanceOf(AuthServiceException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCodes.INSUFFICIENT_SCOPE);
    }

    @Test
    void shouldRequireReauthWhenStoredTokenCannotBeDecrypted() {
        GitlabAuthFacade facade = facade();
        when(accountLinkService.findByTelegramUserId("123"))
                .thenThrow(new TokenCryptoException("Failed to decrypt GitLab token", new IllegalStateException("bad tag")));

        assertThatThrownBy(() -> facade.resolveAccessToken("123", List.of("api")))
                .isInstanceOf(AuthServiceException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCodes.REAUTH_REQUIRED);
    }

    @Test
    void shouldUnlinkAccount() {
        GitlabAuthFacade facade = facade();
        when(accountLinkService.findByTelegramUserId("123"))
                .thenReturn(Optional.of(activeLink(Instant.parse("2026-04-14T11:00:00Z"), Set.of("api"))));
        when(accountLinkService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        GitlabAccountLink result = facade.unlink("123");

        assertThat(result.status()).isEqualTo(LinkStatus.UNLINKED);
        assertThat(result.accessToken()).isNull();
        assertThat(result.refreshToken()).isNull();
    }

    private GitlabAuthFacade facade() {
        return new GitlabAuthFacade(
                linkRequestService,
                accountLinkService,
                gitlabOAuthClient,
                gitlabUserClient,
                properties,
                clock
        );
    }

    private GitlabAccountLink activeLink(Instant expiresAt, Set<String> scopes) {
        return new GitlabAccountLink(
                UUID.randomUUID(),
                "123",
                42L,
                "jdoe",
                LinkStatus.ACTIVE,
                "access-token",
                "refresh-token",
                String.join(" ", scopes),
                scopes,
                expiresAt,
                Instant.parse("2026-04-14T09:00:00Z"),
                Instant.parse("2026-04-14T09:00:00Z"),
                null,
                null,
                null,
                null
        );
    }
}
