package org.nextples.intentprocessor.context.persistence.repository;

import org.nextples.intentprocessor.context.persistence.entity.ConversationContextSnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationContextJpaRepository extends JpaRepository<ConversationContextSnapshotEntity, String> {
}
