package org.nextples.gitlabauthservice.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.nextples.gitlabauthservice.common.util.ErrorCodes;
import org.nextples.gitlabauthservice.common.util.MessageCatalog;
import org.nextples.gitlabauthservice.config.GitlabAuthProperties;
import org.nextples.gitlabauthservice.domain.exception.AuthServiceException;
import org.nextples.gitlabauthservice.domain.model.GitlabLinkRequest;
import org.nextples.gitlabauthservice.domain.model.LinkRequestStatus;
import org.nextples.gitlabauthservice.infrastructure.persistence.mapper.PersistenceMapper;
import org.nextples.gitlabauthservice.infrastructure.persistence.repository.GitlabLinkRequestJpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GitlabLinkRequestService {

    private final GitlabLinkRequestJpaRepository repository;
    private final PersistenceMapper mapper;
    private final GitlabAuthProperties properties;
    private final Clock clock;
    private final SecureTokenGenerator secureTokenGenerator;

    public GitlabLinkRequestService(
            GitlabLinkRequestJpaRepository repository,
            PersistenceMapper mapper,
            GitlabAuthProperties properties,
            Clock clock,
            SecureTokenGenerator secureTokenGenerator
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.properties = properties;
        this.clock = clock;
        this.secureTokenGenerator = secureTokenGenerator;
    }

    @Transactional
    public GitlabLinkRequest create(String telegramUserId) {
        Instant now = Instant.now(clock);
        GitlabLinkRequest request = new GitlabLinkRequest(
                UUID.randomUUID(),
                telegramUserId,
                secureTokenGenerator.generate(),
                secureTokenGenerator.generate(),
                LinkRequestStatus.CREATED,
                now.plusSeconds(properties.getOauth().getRequestTtlMinutes() * 60L),
                now,
                now,
                null,
                null
        );
        return mapper.toDomain(repository.save(mapper.toEntity(request)));
    }

    @Transactional(readOnly = true)
    public GitlabLinkRequest getById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain)
                .orElseThrow(() -> notFound("linkRequestId=" + id));
    }

    @Transactional(readOnly = true)
    public GitlabLinkRequest getByLinkToken(String linkToken) {
        return repository.findByLinkToken(linkToken)
                .map(mapper::toDomain)
                .orElseThrow(() -> notFound("linkToken=" + linkToken));
    }

    @Transactional(readOnly = true)
    public GitlabLinkRequest getByState(String state) {
        return repository.findByState(state)
                .map(mapper::toDomain)
                .orElseThrow(() -> notFound("state=" + state));
    }

    @Transactional
    public GitlabLinkRequest save(GitlabLinkRequest request) {
        return mapper.toDomain(repository.save(mapper.toEntity(request)));
    }

    private AuthServiceException notFound(String details) {
        return new AuthServiceException(
                ErrorCodes.LINK_REQUEST_NOT_FOUND,
                MessageCatalog.LINK_REQUEST_NOT_FOUND,
                details,
                HttpStatus.NOT_FOUND
        );
    }
}
