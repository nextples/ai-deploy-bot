package org.nextples.gitlabauthservice.infrastructure.persistence.mapper;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import org.nextples.gitlabauthservice.domain.model.GitlabAccountLink;
import org.nextples.gitlabauthservice.domain.model.GitlabLinkRequest;
import org.nextples.gitlabauthservice.infrastructure.crypto.TokenCrypto;
import org.nextples.gitlabauthservice.infrastructure.persistence.entity.GitlabAccountLinkEntity;
import org.nextples.gitlabauthservice.infrastructure.persistence.entity.GitlabLinkRequestEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class PersistenceMapper {

    private final TokenCrypto tokenCrypto;

    public PersistenceMapper(TokenCrypto tokenCrypto) {
        this.tokenCrypto = tokenCrypto;
    }

    public GitlabLinkRequestEntity toEntity(GitlabLinkRequest request) {
        GitlabLinkRequestEntity entity = new GitlabLinkRequestEntity();
        entity.setId(request.id());
        entity.setTelegramUserId(request.telegramUserId());
        entity.setLinkToken(request.linkToken());
        entity.setState(request.state());
        entity.setStatus(request.status());
        entity.setExpiresAt(request.expiresAt());
        entity.setCreatedAt(request.createdAt());
        entity.setUpdatedAt(request.updatedAt());
        entity.setFailureCode(request.failureCode());
        entity.setFailureReason(request.failureReason());
        return entity;
    }

    public GitlabLinkRequest toDomain(GitlabLinkRequestEntity entity) {
        return new GitlabLinkRequest(
                entity.getId(),
                entity.getTelegramUserId(),
                entity.getLinkToken(),
                entity.getState(),
                entity.getStatus(),
                entity.getExpiresAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getFailureCode(),
                entity.getFailureReason()
        );
    }

    public GitlabAccountLinkEntity toEntity(GitlabAccountLink link) {
        GitlabAccountLinkEntity entity = new GitlabAccountLinkEntity();
        entity.setId(link.id());
        entity.setTelegramUserId(link.telegramUserId());
        entity.setGitlabUserId(link.gitlabUserId());
        entity.setGitlabUsername(link.gitlabUsername());
        entity.setStatus(link.status());
        entity.setEncryptedAccessToken(tokenCrypto.encrypt(link.accessToken()));
        entity.setEncryptedRefreshToken(tokenCrypto.encrypt(link.refreshToken()));
        entity.setScopeRaw(link.scopeRaw());
        entity.setExpiresAt(link.expiresAt());
        entity.setLinkedAt(link.linkedAt());
        entity.setUpdatedAt(link.updatedAt());
        entity.setLastRefreshedAt(link.lastRefreshedAt());
        entity.setUnlinkedAt(link.unlinkedAt());
        entity.setLastErrorCode(link.lastErrorCode());
        entity.setLastErrorDetails(link.lastErrorDetails());
        return entity;
    }

    public GitlabAccountLink toDomain(GitlabAccountLinkEntity entity) {
        return new GitlabAccountLink(
                entity.getId(),
                entity.getTelegramUserId(),
                entity.getGitlabUserId(),
                entity.getGitlabUsername(),
                entity.getStatus(),
                tokenCrypto.decrypt(entity.getEncryptedAccessToken()),
                tokenCrypto.decrypt(entity.getEncryptedRefreshToken()),
                entity.getScopeRaw(),
                parseScopes(entity.getScopeRaw()),
                entity.getExpiresAt(),
                entity.getLinkedAt(),
                entity.getUpdatedAt(),
                entity.getLastRefreshedAt(),
                entity.getUnlinkedAt(),
                entity.getLastErrorCode(),
                entity.getLastErrorDetails()
        );
    }

    private Set<String> parseScopes(String scopeRaw) {
        if (!StringUtils.hasText(scopeRaw)) {
            return Set.of();
        }
        return Arrays.stream(scopeRaw.trim().split("\\s+"))
                .filter(StringUtils::hasText)
                .collect(LinkedHashSet::new, Set::add, Set::addAll);
    }
}
