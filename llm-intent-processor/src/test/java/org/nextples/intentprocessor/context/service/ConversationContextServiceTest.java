package org.nextples.intentprocessor.context.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.config.IntentProcessorProperties;
import org.nextples.intentprocessor.context.model.ConversationContextSnapshot;
import org.nextples.intentprocessor.context.port.ConversationContextRepositoryPort;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.dto.ProcessingStatus;
import org.nextples.intentprocessor.model.NluResult;

class ConversationContextServiceTest {

    @Test
    void shouldResolveImplicitReleaseStatusFromActiveSnapshot() {
        InMemoryConversationContextRepository repository = new InMemoryConversationContextRepository();
        repository.save(ConversationContextSnapshot.builder()
                .scopeKey("telegram:chat:chat-1")
                .sourceChannel("telegram")
                .chatId("chat-1")
                .telegramUserId("user-1")
                .chatType("private")
                .activeReleaseVersion("2026.04.20_003")
                .activePipelineId(2118L)
                .updatedAt(Instant.parse("2026-04-20T12:00:00Z"))
                .build());

        ConversationContextService service = new ConversationContextService(repository, new IntentProcessorProperties());
        ProcessingRequest request = request();
        ConversationContextSession session = service.prepare(request);

        NluResult resolved = service.resolve(session, NluResult.builder()
                .intent("GET_RELEASE_STATUS")
                .confidence(0.91d)
                .arguments(Map.of())
                .build());

        assertThat(resolved.getArguments()).containsEntry("releaseVersion", "2026.04.20_003");
        assertThat(session.request().getContext()).contains("activePipelineId=2118");
    }

    @Test
    void shouldPersistReleaseMetadataFromSuccessfulCommand() {
        InMemoryConversationContextRepository repository = new InMemoryConversationContextRepository();
        ConversationContextService service = new ConversationContextService(repository, new IntentProcessorProperties());
        ConversationContextSession session = service.prepare(request());

        service.update(
                session,
                NluResult.builder()
                        .intent("INITIATE_RELEASE")
                        .confidence(0.95d)
                        .arguments(Map.of("targetEnvironment", "test"))
                        .build(),
                ProcessingResponse.builder()
                        .commandType("INITIATE_RELEASE")
                        .status(ProcessingStatus.SUCCESS)
                        .metadata(Map.of(
                                "releaseVersion", "2026.04.20_003",
                                "pipelineId", 2118,
                                "deploymentId", "dep-1",
                                "status", "DEPLOY_REQUESTED"
                        ))
                        .build()
        );

        ConversationContextSnapshot snapshot = repository.findByScopeKey("telegram:chat:chat-1").orElseThrow();
        assertThat(snapshot.getLastEnvironment()).isEqualTo("test");
        assertThat(snapshot.getActiveReleaseVersion()).isEqualTo("2026.04.20_003");
        assertThat(snapshot.getActivePipelineId()).isEqualTo(2118L);
        assertThat(snapshot.getLastCommandType()).isEqualTo("INITIATE_RELEASE");
    }

    private ProcessingRequest request() {
        ProcessingRequest request = new ProcessingRequest();
        request.setSourceChannel("telegram");
        request.setChatType("private");
        request.setTelegramUserId("user-1");
        request.setChatId("chat-1");
        request.setMessageId("message-1");
        request.setText("покажи статус");
        request.setCorrelationId("corr-1");
        request.setTimestamp(Instant.parse("2026-04-20T12:05:00Z"));
        return request;
    }

    private static final class InMemoryConversationContextRepository implements ConversationContextRepositoryPort {

        private final java.util.Map<String, ConversationContextSnapshot> storage = new java.util.HashMap<>();

        @Override
        public Optional<ConversationContextSnapshot> findByScopeKey(String scopeKey) {
            return Optional.ofNullable(storage.get(scopeKey));
        }

        @Override
        public ConversationContextSnapshot save(ConversationContextSnapshot snapshot) {
            storage.put(snapshot.getScopeKey(), snapshot);
            return snapshot;
        }
    }
}
