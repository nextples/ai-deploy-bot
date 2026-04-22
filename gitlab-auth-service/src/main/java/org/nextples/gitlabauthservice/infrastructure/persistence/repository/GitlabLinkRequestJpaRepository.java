package org.nextples.gitlabauthservice.infrastructure.persistence.repository;

import java.util.Optional;
import java.util.UUID;
import org.nextples.gitlabauthservice.infrastructure.persistence.entity.GitlabLinkRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GitlabLinkRequestJpaRepository extends JpaRepository<GitlabLinkRequestEntity, UUID> {

    Optional<GitlabLinkRequestEntity> findByLinkToken(String linkToken);

    Optional<GitlabLinkRequestEntity> findByState(String state);
}
