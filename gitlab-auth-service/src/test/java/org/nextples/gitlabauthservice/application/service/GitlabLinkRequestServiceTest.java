package org.nextples.gitlabauthservice.application.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nextples.gitlabauthservice.config.GitlabAuthProperties;
import org.nextples.gitlabauthservice.infrastructure.persistence.entity.GitlabLinkRequestEntity;
import org.nextples.gitlabauthservice.infrastructure.persistence.mapper.PersistenceMapper;
import org.nextples.gitlabauthservice.infrastructure.persistence.repository.GitlabLinkRequestJpaRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GitlabLinkRequestServiceTest {

    private GitlabLinkRequestJpaRepository repository;
    private PersistenceMapper mapper;
    private GitlabAuthProperties properties;

    @BeforeEach
    void setUp() {
        repository = mock(GitlabLinkRequestJpaRepository.class);
        mapper = new PersistenceMapper(new NoOpTokenCrypto());
        properties = new GitlabAuthProperties();
        properties.getOauth().setRequestTtlMinutes(15);
    }

    @Test
    void shouldCreateLinkRequestWithTtl() {
        when(repository.save(any(GitlabLinkRequestEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        GitlabLinkRequestService service = new GitlabLinkRequestService(
                repository,
                mapper,
                properties,
                Clock.fixed(Instant.parse("2026-04-14T10:00:00Z"), ZoneOffset.UTC),
                new SecureTokenGenerator()
        );

        var result = service.create("123456789");

        assertThat(result.telegramUserId()).isEqualTo("123456789");
        assertThat(result.expiresAt()).isEqualTo(Instant.parse("2026-04-14T10:15:00Z"));
        assertThat(result.linkToken()).isNotBlank();
        assertThat(result.state()).isNotBlank();
    }
}
