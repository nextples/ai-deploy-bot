package org.nextples.gitlabauthservice.infrastructure.persistence.repository;

import java.util.Optional;
import java.util.UUID;
import org.nextples.gitlabauthservice.infrastructure.persistence.entity.GitlabAccountLinkEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GitlabAccountLinkJpaRepository extends JpaRepository<GitlabAccountLinkEntity, UUID> {

    Optional<GitlabAccountLinkEntity> findByTelegramUserId(String telegramUserId);
}
