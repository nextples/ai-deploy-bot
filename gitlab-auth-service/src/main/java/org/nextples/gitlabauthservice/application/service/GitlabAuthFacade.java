package org.nextples.gitlabauthservice.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.nextples.gitlabauthservice.common.util.ErrorCodes;
import org.nextples.gitlabauthservice.common.util.MessageCatalog;
import org.nextples.gitlabauthservice.config.GitlabAuthProperties;
import org.nextples.gitlabauthservice.domain.exception.AuthServiceException;
import org.nextples.gitlabauthservice.domain.exception.OAuthClientException;
import org.nextples.gitlabauthservice.domain.model.GitlabAccountLink;
import org.nextples.gitlabauthservice.domain.model.GitlabLinkRequest;
import org.nextples.gitlabauthservice.domain.model.GitlabOAuthTokenBundle;
import org.nextples.gitlabauthservice.domain.model.GitlabUserProfile;
import org.nextples.gitlabauthservice.domain.model.LinkRequestStatus;
import org.nextples.gitlabauthservice.domain.model.LinkStatus;
import org.nextples.gitlabauthservice.domain.model.ResolvedAccessToken;
import org.nextples.gitlabauthservice.infrastructure.crypto.TokenCryptoException;
import org.nextples.gitlabauthservice.infrastructure.oauth.GitlabOAuthClient;
import org.nextples.gitlabauthservice.infrastructure.oauth.GitlabUserClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class GitlabAuthFacade {

    private final GitlabLinkRequestService linkRequestService;
    private final GitlabAccountLinkService accountLinkService;
    private final GitlabOAuthClient gitlabOAuthClient;
    private final GitlabUserClient gitlabUserClient;
    private final GitlabAuthProperties properties;
    private final Clock clock;

    public GitlabAuthFacade(
            GitlabLinkRequestService linkRequestService,
            GitlabAccountLinkService accountLinkService,
            GitlabOAuthClient gitlabOAuthClient,
            GitlabUserClient gitlabUserClient,
            GitlabAuthProperties properties,
            Clock clock
    ) {
        this.linkRequestService = linkRequestService;
        this.accountLinkService = accountLinkService;
        this.gitlabOAuthClient = gitlabOAuthClient;
        this.gitlabUserClient = gitlabUserClient;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public GitlabLinkRequest createLinkRequest(String telegramUserId) {
        return linkRequestService.create(telegramUserId);
    }

    @Transactional
    public String prepareOAuthRedirect(String linkToken) {
        GitlabLinkRequest request = requireActiveRequest(linkRequestService.getByLinkToken(linkToken));
        linkRequestService.save(new GitlabLinkRequest(
                request.id(),
                request.telegramUserId(),
                request.linkToken(),
                request.state(),
                LinkRequestStatus.REDIRECTED,
                request.expiresAt(),
                request.createdAt(),
                Instant.now(clock),
                null,
                null
        ));
        return gitlabOAuthClient.buildAuthorizeUrl(request.state());
    }

    @Transactional
    public String handleCallback(String state, String code, String error, String errorDescription) {
        GitlabLinkRequest request = requireActiveRequest(linkRequestService.getByState(state));
        if (StringUtils.hasText(error)) {
            String details = StringUtils.hasText(errorDescription) ? errorDescription : error;
            markRequestFailed(request, ErrorCodes.OAUTH_CALLBACK_ERROR, details);
            throw new AuthServiceException(
                    ErrorCodes.OAUTH_CALLBACK_ERROR,
                    MessageCatalog.OAUTH_CALLBACK_ERROR,
                    details,
                    HttpStatus.BAD_REQUEST
            );
        }
        if (!StringUtils.hasText(code)) {
            markRequestFailed(request, ErrorCodes.OAUTH_TOKEN_EXCHANGE_FAILED, "Missing authorization code");
            throw new AuthServiceException(
                    ErrorCodes.OAUTH_TOKEN_EXCHANGE_FAILED,
                    MessageCatalog.OAUTH_TOKEN_EXCHANGE_FAILED,
                    "Missing authorization code",
                    HttpStatus.BAD_REQUEST
            );
        }
        try {
            GitlabOAuthTokenBundle tokenBundle = gitlabOAuthClient.exchangeCode(code);
            GitlabUserProfile userProfile = gitlabUserClient.getCurrentUser(tokenBundle.accessToken());
            accountLinkService.initializeOrUpdate(
                    findExistingLinkForUpdate(request.telegramUserId()),
                    request.telegramUserId(),
                    userProfile.id(),
                    userProfile.username(),
                    tokenBundle.accessToken(),
                    tokenBundle.refreshToken(),
                    tokenBundle.scopeRaw(),
                    tokenBundle.scopes(),
                    tokenBundle.expiresAt()
            );
            linkRequestService.save(new GitlabLinkRequest(
                    request.id(),
                    request.telegramUserId(),
                    request.linkToken(),
                    request.state(),
                    LinkRequestStatus.COMPLETED,
                    request.expiresAt(),
                    request.createdAt(),
                    Instant.now(clock),
                    null,
                    null
            ));
            return "GitLab account linked successfully for Telegram user " + request.telegramUserId();
        } catch (OAuthClientException exception) {
            markRequestFailed(request, ErrorCodes.OAUTH_TOKEN_EXCHANGE_FAILED, exception.getMessage());
            throw new AuthServiceException(
                    ErrorCodes.OAUTH_TOKEN_EXCHANGE_FAILED,
                    MessageCatalog.OAUTH_TOKEN_EXCHANGE_FAILED,
                    exception.getMessage(),
                    HttpStatus.BAD_GATEWAY
            );
        }
    }

    @Transactional(readOnly = true)
    public GitlabLinkRequest getLinkRequest(UUID linkRequestId) {
        return linkRequestService.getById(linkRequestId);
    }

    @Transactional(readOnly = true)
    public GitlabAccountLink getLinkStatus(String telegramUserId) {
        return findExistingLink(telegramUserId)
                .orElseThrow(() -> new AuthServiceException(
                        ErrorCodes.NOT_LINKED,
                        MessageCatalog.NOT_LINKED,
                        "telegramUserId=" + telegramUserId,
                        HttpStatus.NOT_FOUND
                ));
    }

    @Transactional
    public ResolvedAccessToken resolveAccessToken(String telegramUserId, List<String> requiredScopes) {
        GitlabAccountLink link = getLinkedAccount(telegramUserId);
        if (link.status() == LinkStatus.REAUTH_REQUIRED || link.status() == LinkStatus.BROKEN) {
            throw new AuthServiceException(
                    ErrorCodes.REAUTH_REQUIRED,
                    MessageCatalog.REAUTH_REQUIRED,
                    link.lastErrorDetails(),
                    HttpStatus.UNAUTHORIZED
            );
        }
        if (link.status() == LinkStatus.UNLINKED || link.status() == LinkStatus.REVOKED) {
            throw new AuthServiceException(
                    ErrorCodes.NOT_LINKED,
                    MessageCatalog.NOT_LINKED,
                    "Link is inactive",
                    HttpStatus.NOT_FOUND
            );
        }
        if (!hasScopes(link.scopes(), requiredScopes)) {
            throw new AuthServiceException(
                    ErrorCodes.INSUFFICIENT_SCOPE,
                    MessageCatalog.INSUFFICIENT_SCOPE,
                    "requiredScopes=" + requiredScopes,
                    HttpStatus.FORBIDDEN
            );
        }
        GitlabAccountLink resolved = shouldRefresh(link.expiresAt()) ? refreshLink(link) : link;
        return new ResolvedAccessToken(
                resolved.telegramUserId(),
                resolved.gitlabUserId(),
                resolved.gitlabUsername(),
                resolved.accessToken(),
                resolved.expiresAt(),
                resolved.scopeRaw()
        );
    }

    @Transactional
    public ResolvedAccessToken forceRefresh(String telegramUserId) {
        GitlabAccountLink refreshed = refreshLink(getLinkedAccount(telegramUserId));
        return new ResolvedAccessToken(
                refreshed.telegramUserId(),
                refreshed.gitlabUserId(),
                refreshed.gitlabUsername(),
                refreshed.accessToken(),
                refreshed.expiresAt(),
                refreshed.scopeRaw()
        );
    }

    @Transactional
    public GitlabAccountLink unlink(String telegramUserId) {
        GitlabAccountLink link = getLinkedAccount(telegramUserId);
        Instant now = Instant.now(clock);
        return accountLinkService.save(new GitlabAccountLink(
                link.id(),
                link.telegramUserId(),
                link.gitlabUserId(),
                link.gitlabUsername(),
                LinkStatus.UNLINKED,
                null,
                null,
                link.scopeRaw(),
                link.scopes(),
                null,
                link.linkedAt(),
                now,
                link.lastRefreshedAt(),
                now,
                null,
                null
        ));
    }

    private GitlabAccountLink refreshLink(GitlabAccountLink link) {
        try {
            GitlabOAuthTokenBundle refreshed = gitlabOAuthClient.refresh(link.refreshToken());
            return accountLinkService.save(new GitlabAccountLink(
                    link.id(),
                    link.telegramUserId(),
                    link.gitlabUserId(),
                    link.gitlabUsername(),
                    LinkStatus.ACTIVE,
                    refreshed.accessToken(),
                    refreshed.refreshToken(),
                    refreshed.scopeRaw(),
                    refreshed.scopes(),
                    refreshed.expiresAt(),
                    link.linkedAt(),
                    Instant.now(clock),
                    Instant.now(clock),
                    null,
                    null,
                    null
            ));
        } catch (OAuthClientException exception) {
            accountLinkService.save(new GitlabAccountLink(
                    link.id(),
                    link.telegramUserId(),
                    link.gitlabUserId(),
                    link.gitlabUsername(),
                    LinkStatus.REAUTH_REQUIRED,
                    null,
                    null,
                    link.scopeRaw(),
                    link.scopes(),
                    null,
                    link.linkedAt(),
                    Instant.now(clock),
                    link.lastRefreshedAt(),
                    link.unlinkedAt(),
                    ErrorCodes.TOKEN_REFRESH_FAILED,
                    exception.getMessage()
            ));
            throw new AuthServiceException(
                    ErrorCodes.TOKEN_REFRESH_FAILED,
                    MessageCatalog.TOKEN_REFRESH_FAILED,
                    exception.getMessage(),
                    HttpStatus.UNAUTHORIZED
            );
        }
    }

    private GitlabAccountLink getLinkedAccount(String telegramUserId) {
        return findExistingLink(telegramUserId)
                .orElseThrow(() -> new AuthServiceException(
                        ErrorCodes.NOT_LINKED,
                        MessageCatalog.NOT_LINKED,
                        "telegramUserId=" + telegramUserId,
                        HttpStatus.NOT_FOUND
                ));
    }

    private Optional<GitlabAccountLink> findExistingLink(String telegramUserId) {
        try {
            return accountLinkService.findByTelegramUserId(telegramUserId);
        } catch (TokenCryptoException exception) {
            throw reauthRequired(exception);
        }
    }

    private Optional<GitlabAccountLink> findExistingLinkForUpdate(String telegramUserId) {
        try {
            return accountLinkService.findByTelegramUserId(telegramUserId);
        } catch (TokenCryptoException exception) {
            return Optional.empty();
        }
    }

    private AuthServiceException reauthRequired(TokenCryptoException exception) {
        return new AuthServiceException(
                ErrorCodes.REAUTH_REQUIRED,
                MessageCatalog.REAUTH_REQUIRED,
                "Stored GitLab token can no longer be decrypted. Re-link the account.",
                HttpStatus.UNAUTHORIZED
        );
    }

    private GitlabLinkRequest requireActiveRequest(GitlabLinkRequest request) {
        if (request.expiresAt().isBefore(Instant.now(clock))) {
            linkRequestService.save(new GitlabLinkRequest(
                    request.id(),
                    request.telegramUserId(),
                    request.linkToken(),
                    request.state(),
                    LinkRequestStatus.EXPIRED,
                    request.expiresAt(),
                    request.createdAt(),
                    Instant.now(clock),
                    ErrorCodes.LINK_REQUEST_EXPIRED,
                    MessageCatalog.LINK_REQUEST_EXPIRED
            ));
            throw new AuthServiceException(
                    ErrorCodes.LINK_REQUEST_EXPIRED,
                    MessageCatalog.LINK_REQUEST_EXPIRED,
                    "linkRequestId=" + request.id(),
                    HttpStatus.GONE
            );
        }
        return request;
    }

    private void markRequestFailed(GitlabLinkRequest request, String errorCode, String reason) {
        linkRequestService.save(new GitlabLinkRequest(
                request.id(),
                request.telegramUserId(),
                request.linkToken(),
                request.state(),
                LinkRequestStatus.FAILED,
                request.expiresAt(),
                request.createdAt(),
                Instant.now(clock),
                errorCode,
                reason
        ));
    }

    private boolean shouldRefresh(Instant expiresAt) {
        if (expiresAt == null) {
            return true;
        }
        return !Instant.now(clock).isBefore(expiresAt.minusSeconds(properties.getOauth().getRefreshBeforeSeconds()));
    }

    private boolean hasScopes(Set<String> grantedScopes, List<String> requiredScopes) {
        return requiredScopes == null || requiredScopes.isEmpty() || grantedScopes.containsAll(requiredScopes);
    }
}
