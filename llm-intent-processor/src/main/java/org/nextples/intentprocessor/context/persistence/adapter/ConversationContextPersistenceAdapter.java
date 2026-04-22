package org.nextples.intentprocessor.context.persistence.adapter;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.nextples.intentprocessor.context.model.ConversationContextSnapshot;
import org.nextples.intentprocessor.context.persistence.mapper.ConversationContextPersistenceMapper;
import org.nextples.intentprocessor.context.persistence.repository.ConversationContextJpaRepository;
import org.nextples.intentprocessor.context.port.ConversationContextRepositoryPort;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConversationContextPersistenceAdapter implements ConversationContextRepositoryPort {

    private final ConversationContextJpaRepository repository;
    private final ConversationContextPersistenceMapper mapper;

    @Override
    public Optional<ConversationContextSnapshot> findByScopeKey(String scopeKey) {
        return repository.findById(scopeKey).map(mapper::toModel);
    }

    @Override
    public ConversationContextSnapshot save(ConversationContextSnapshot snapshot) {
        return mapper.toModel(repository.save(mapper.toEntity(snapshot)));
    }
}
