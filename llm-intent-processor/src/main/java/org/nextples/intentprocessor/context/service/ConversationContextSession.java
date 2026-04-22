package org.nextples.intentprocessor.context.service;

import org.nextples.intentprocessor.context.model.ConversationContextSnapshot;
import org.nextples.intentprocessor.dto.ProcessingRequest;

public record ConversationContextSession(
        ProcessingRequest request,
        ConversationContextSnapshot storedSnapshot,
        ConversationContextSnapshot activeSnapshot
) {
}
