package org.nextples.gitlabauthservice.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.nextples.gitlabauthservice.domain.model.GitlabAccountLink;
import org.nextples.gitlabauthservice.domain.model.LinkStatus;
import org.nextples.gitlabauthservice.infrastructure.persistence.entity.GitlabAccountLinkEntity;
import org.nextples.gitlabauthservice.infrastructure.persistence.mapper.PersistenceMapper;
import org.nextples.gitlabauthservice.infrastructure.persistence.repository.GitlabAccountLinkJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GitlabAccountLinkService {

    private final GitlabAccountLinkJpaRepository repository;
    private final PersistenceMapper mapper;
    private final Clock clock;

    public GitlabAccountLinkService(
            GitlabAccountLinkJpaRepository repository,
            PersistenceMapper mapper,
            Clock clock
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Optional<GitlabAccountLink> findByTelegramUserId(String telegramUserId) {
        return repository.findByTelegramUserId(telegramUserId).map(mapper::toDomain);
    }

    @Transactional
    public GitlabAccountLink save(GitlabAccountLink link) {
        return mapper.toDomain(repository.save(mapper.toEntity(link)));
    }

    public GitlabAccountLink initializeOrUpdate(
            Optional<GitlabAccountLink> existingLink,
            String telegramUserId,
            Long gitlabUserId,
            String gitlabUsername,
            String accessToken,
            String refreshToken,
            String scopeRaw,
            Set<String> scopes,
            Instant expiresAt
    ) {
        Instant now = Instant.now(clock);
        GitlabAccountLink current = existingLink.orElse(null);
        Optional<GitlabAccountLinkEntity> existingEntity = repository.findByTelegramUserId(telegramUserId);
        return save(new GitlabAccountLink(
                current != null
                        ? current.id()
                        : existingEntity.map(GitlabAccountLinkEntity::getId).orElse(UUID.randomUUID()),
                telegramUserId,
                gitlabUserId,
                gitlabUsername,
                LinkStatus.ACTIVE,
                accessToken,
                refreshToken,
                scopeRaw,
                scopes,
                expiresAt,
                current != null
                        ? current.linkedAt()
                        : existingEntity.map(GitlabAccountLinkEntity::getLinkedAt).orElse(now),
                now,
                current != null
                        ? current.lastRefreshedAt()
                        : existingEntity.map(GitlabAccountLinkEntity::getLastRefreshedAt).orElse(null),
                null,
                null,
                null
        ));
    }
}
