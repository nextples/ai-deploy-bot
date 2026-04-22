package org.nextples.intentprocessor.context.port;

import java.util.Optional;
import org.nextples.intentprocessor.context.model.ConversationContextSnapshot;

public interface ConversationContextRepositoryPort {

    Optional<ConversationContextSnapshot> findByScopeKey(String scopeKey);

    ConversationContextSnapshot save(ConversationContextSnapshot snapshot);
}
