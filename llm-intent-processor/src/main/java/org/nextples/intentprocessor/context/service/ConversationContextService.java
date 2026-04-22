package org.nextples.intentprocessor.context.service;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.nextples.intentprocessor.config.IntentProcessorProperties;
import org.nextples.intentprocessor.context.model.ConversationContextSnapshot;
import org.nextples.intentprocessor.context.port.ConversationContextRepositoryPort;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ConversationContextService {

    private static final String DEFAULT_SOURCE_CHANNEL = "telegram";

    private final ConversationContextRepositoryPort repositoryPort;
    private final IntentProcessorProperties properties;

    public ConversationContextSession prepare(ProcessingRequest request) {
        request.setSourceChannel(resolveSourceChannel(request));

        ConversationContextSnapshot storedSnapshot = repositoryPort.findByScopeKey(buildScopeKey(request)).orElse(null);
        ConversationContextSnapshot activeSnapshot = isActive(storedSnapshot, request.getTimestamp()) ? storedSnapshot : null;

        request.setContext(buildContextPayload(request, activeSnapshot));
        return new ConversationContextSession(request, storedSnapshot, activeSnapshot);
    }

    public NluResult resolve(ConversationContextSession session, NluResult nluResult) {
        if (nluResult == null || !SupportedIntent.GET_RELEASE_STATUS.name().equals(nluResult.getIntent())) {
            return nluResult;
        }

        Map<String, String> arguments = nluResult.getArguments() != null
                ? new LinkedHashMap<>(nluResult.getArguments())
                : new LinkedHashMap<>();

        if (hasStatusTarget(arguments)) {
            return nluResult;
        }

        ConversationContextSnapshot snapshot = session.activeSnapshot();
        if (snapshot == null) {
            return nluResult;
        }

        if (StringUtils.hasText(snapshot.getActiveReleaseVersion())) {
            arguments.put("releaseVersion", snapshot.getActiveReleaseVersion());
        } else if (snapshot.getActivePipelineId() != null) {
            arguments.put("pipelineId", String.valueOf(snapshot.getActivePipelineId()));
        } else if (StringUtils.hasText(snapshot.getLastReleaseVersion())) {
            arguments.put("releaseVersion", snapshot.getLastReleaseVersion());
        } else if (snapshot.getLastPipelineId() != null) {
            arguments.put("pipelineId", String.valueOf(snapshot.getLastPipelineId()));
        } else {
            return nluResult;
        }

        return NluResult.builder()
                .text(nluResult.getText())
                .intent(nluResult.getIntent())
                .confidence(nluResult.getConfidence())
                .arguments(arguments)
                .entities(nluResult.getEntities())
                .response(nluResult.getResponse())
                .rawResponse(nluResult.getRawResponse())
                .build();
    }

    public void update(
            ConversationContextSession session,
            NluResult nluResult,
            ProcessingResponse response
    ) {
        ProcessingRequest request = session.request();
        ConversationContextSnapshot baseSnapshot = session.storedSnapshot() != null
                ? session.storedSnapshot()
                : ConversationContextSnapshot.builder()
                        .scopeKey(buildScopeKey(request))
                        .sourceChannel(request.getSourceChannel())
                        .chatId(request.getChatId())
                        .telegramUserId(request.getTelegramUserId())
                        .chatType(request.getChatType())
                        .build();

        Map<String, String> nluArguments = nluResult != null && nluResult.getArguments() != null
                ? nluResult.getArguments()
                : Map.of();
        Map<String, Object> metadata = response != null && response.getMetadata() != null
                ? response.getMetadata()
                : Map.of();

        String releaseVersion = firstNonBlank(
                stringValue(metadata.get("releaseVersion")),
                nluArguments.get("releaseVersion")
        );
        Long pipelineId = firstNonNull(
                longValue(metadata.get("pipelineId")),
                longValue(nluArguments.get("pipelineId"))
        );
        String deploymentId = stringValue(metadata.get("deploymentId"));
        String environment = firstNonBlank(
                stringValue(metadata.get("environment")),
                nluArguments.get("targetEnvironment"),
                nluArguments.get("environment"),
                baseSnapshot.getLastEnvironment()
        );

        ConversationContextSnapshot updatedSnapshot = baseSnapshot.toBuilder()
                .sourceChannel(request.getSourceChannel())
                .chatId(request.getChatId())
                .telegramUserId(request.getTelegramUserId())
                .chatType(request.getChatType())
                .lastCommandType(response != null ? response.getCommandType() : baseSnapshot.getLastCommandType())
                .lastReleaseVersion(firstNonBlank(releaseVersion, baseSnapshot.getLastReleaseVersion()))
                .lastPipelineId(firstNonNull(pipelineId, baseSnapshot.getLastPipelineId()))
                .lastDeploymentId(firstNonBlank(deploymentId, baseSnapshot.getLastDeploymentId()))
                .lastEnvironment(environment)
                .lastResultStatus(response != null && response.getStatus() != null
                        ? response.getStatus().name()
                        : baseSnapshot.getLastResultStatus())
                .activeReleaseVersion(firstNonBlank(releaseVersion, baseSnapshot.getActiveReleaseVersion()))
                .activePipelineId(firstNonNull(pipelineId, baseSnapshot.getActivePipelineId()))
                .activeDeploymentId(firstNonBlank(deploymentId, baseSnapshot.getActiveDeploymentId()))
                .activeStatus(firstNonBlank(stringValue(metadata.get("status")), baseSnapshot.getActiveStatus()))
                .lastMessageId(request.getMessageId())
                .lastReplyToMessageId(request.getReplyToMessageId())
                .lastUpdateId(request.getUpdateId())
                .lastCorrelationId(request.getCorrelationId())
                .updatedAt(request.getTimestamp())
                .build();

        repositoryPort.save(updatedSnapshot);
    }

    private boolean hasStatusTarget(Map<String, String> arguments) {
        return StringUtils.hasText(arguments.get("releaseVersion")) || StringUtils.hasText(arguments.get("pipelineId"));
    }

    private boolean isActive(ConversationContextSnapshot snapshot, Instant requestTimestamp) {
        if (snapshot == null || snapshot.getUpdatedAt() == null) {
            return false;
        }
        Instant now = requestTimestamp != null ? requestTimestamp : Instant.now();
        Instant expiryThreshold = now.minus(Duration.ofHours(properties.getConversationContextTtlHours()));
        return !snapshot.getUpdatedAt().isBefore(expiryThreshold);
    }

    private String buildContextPayload(ProcessingRequest request, ConversationContextSnapshot snapshot) {
        StringBuilder builder = new StringBuilder();
        builder.append("sourceChannel=").append(resolveSourceChannel(request)).append("\n");
        builder.append("chatId=").append(request.getChatId()).append("\n");
        builder.append("telegramUserId=").append(request.getTelegramUserId());
        if (StringUtils.hasText(request.getContext())) {
            builder.append("\nincomingContext=").append(request.getContext());
        }

        if (StringUtils.hasText(request.getChatType())) {
            builder.append("\nchatType=").append(request.getChatType());
        }
        if (request.getReplyToMessageId() != null) {
            builder.append("\nreplyToMessageId=").append(request.getReplyToMessageId());
        }
        if (request.getUpdateId() != null) {
            builder.append("\nupdateId=").append(request.getUpdateId());
        }
        if (snapshot == null) {
            return builder.toString();
        }

        builder.append("\ncontextScope=").append(snapshot.getScopeKey());
        append(builder, "lastCommandType", snapshot.getLastCommandType());
        append(builder, "lastReleaseVersion", snapshot.getLastReleaseVersion());
        append(builder, "lastPipelineId", snapshot.getLastPipelineId());
        append(builder, "lastDeploymentId", snapshot.getLastDeploymentId());
        append(builder, "lastEnvironment", snapshot.getLastEnvironment());
        append(builder, "lastResultStatus", snapshot.getLastResultStatus());
        append(builder, "activeReleaseVersion", snapshot.getActiveReleaseVersion());
        append(builder, "activePipelineId", snapshot.getActivePipelineId());
        append(builder, "activeDeploymentId", snapshot.getActiveDeploymentId());
        append(builder, "activeStatus", snapshot.getActiveStatus());
        append(builder, "contextUpdatedAt", snapshot.getUpdatedAt());
        return builder.toString();
    }

    private void append(StringBuilder builder, String key, Object value) {
        if (value != null && StringUtils.hasText(String.valueOf(value))) {
            builder.append("\n").append(key).append("=").append(value);
        }
    }

    private String buildScopeKey(ProcessingRequest request) {
        String sourceChannel = resolveSourceChannel(request);
        if ("private".equalsIgnoreCase(request.getChatType())) {
            return sourceChannel + ":chat:" + request.getChatId();
        }
        return sourceChannel + ":chat:" + request.getChatId() + ":user:" + request.getTelegramUserId();
    }

    private String resolveSourceChannel(ProcessingRequest request) {
        return StringUtils.hasText(request.getSourceChannel()) ? request.getSourceChannel() : DEFAULT_SOURCE_CHANNEL;
    }

    private String stringValue(Object value) {
        return value != null ? String.valueOf(value) : null;
    }

    private Long longValue(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    @SafeVarargs
    private final <T> T firstNonNull(T... values) {
        for (T value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return null;
    }
}
