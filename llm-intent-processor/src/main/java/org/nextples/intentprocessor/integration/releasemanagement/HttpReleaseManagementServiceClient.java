package org.nextples.intentprocessor.integration.releasemanagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.channel.ChannelOption;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.common.util.ErrorMessageCatalog;
import org.nextples.intentprocessor.common.util.UserFacingMessageResolver;
import org.nextples.intentprocessor.config.IntentProcessorProperties;
import org.nextples.intentprocessor.config.ReleaseManagementClientProperties;
import org.nextples.intentprocessor.integration.releasemanagement.dto.InitiateReleaseManagementRequest;
import org.nextples.intentprocessor.integration.releasemanagement.dto.InitiateReleaseManagementResponse;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientOutcome;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientResult;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementErrorResponse;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusClientResult;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusManagementResponse;
import org.nextples.intentprocessor.service.pipeline.commands.release.GetReleaseStatusCommand;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseCommand;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.netty.http.client.HttpClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class HttpReleaseManagementServiceClient implements ReleaseManagementServiceClient {

    private static final String INITIATE_RELEASE = "INITIATE_RELEASE";
    private static final String GET_RELEASE_STATUS = "GET_RELEASE_STATUS";

    private final ReleaseManagementClientProperties clientProperties;
    private final IntentProcessorProperties intentProcessorProperties;
    private final ObjectMapper objectMapper;

    @Override
    public ReleaseManagementClientResult initiateRelease(InitiateReleaseCommand command) {
        InitiateReleaseManagementRequest request = InitiateReleaseManagementRequest.builder()
                .environment(command.getTargetEnvironment())
                .actorTelegramUserId(command.getTelegramUserId())
                .chatId(command.getChatId())
                .correlationId(command.getCorrelationId())
                .originalText(command.getOriginalText())
                .sourceMode(command.getSourceMode().name())
                .requestedProjectGroup(command.getRequestedProjectGroup())
                .releaseScope(command.getReleaseScope())
                .build();

        try {
            return buildClient()
                    .post()
                    .uri(clientProperties.getInitiatePath())
                    .bodyValue(request)
                    .exchangeToMono(response -> {
                        HttpStatusCode status = response.statusCode();
                        if (status.is2xxSuccessful()) {
                            return response.bodyToMono(InitiateReleaseManagementResponse.class)
                                    .map(this::toInitiationSuccessResult);
                        }
                        return response.bodyToMono(ReleaseManagementErrorResponse.class)
                                .defaultIfEmpty(new ReleaseManagementErrorResponse())
                                .map(error -> toInitiationErrorResult(status, error));
                    })
                    .block(Duration.ofMillis(clientProperties.getReadTimeoutMs()));
        } catch (WebClientRequestException exception) {
            throw transportException(exception);
        }
    }

    @Override
    public ReleaseStatusClientResult getReleaseStatus(GetReleaseStatusCommand command) {
        String path = StringUtils.hasText(command.getReleaseVersion())
                ? clientProperties.getStatusByVersionPath()
                : clientProperties.getStatusByPipelinePath();
        Object identifier = StringUtils.hasText(command.getReleaseVersion())
                ? command.getReleaseVersion()
                : command.getPipelineId();

        try {
            return buildClient()
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path(path)
                            .build(identifier))
                    .exchangeToMono(response -> {
                        HttpStatusCode status = response.statusCode();
                        if (status.is2xxSuccessful()) {
                            return response.bodyToMono(ReleaseStatusManagementResponse.class)
                                    .map(this::toStatusSuccessResult);
                        }
                        return response.bodyToMono(ReleaseManagementErrorResponse.class)
                                .defaultIfEmpty(new ReleaseManagementErrorResponse())
                                .map(error -> toStatusErrorResult(status, error));
                    })
                    .block(Duration.ofMillis(clientProperties.getReadTimeoutMs()));
        } catch (WebClientRequestException exception) {
            throw transportException(exception);
        }
    }

    private WebClient buildClient() {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, clientProperties.getConnectTimeoutMs())
                .responseTimeout(Duration.ofMillis(clientProperties.getReadTimeoutMs()));

        return WebClient.builder()
                .baseUrl(clientProperties.getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    private ReleaseManagementClientException transportException(WebClientRequestException exception) {
        return new ReleaseManagementClientException(
                ErrorMessageCatalog.FAILED_TO_CALL_RELEASE_MANAGEMENT_SERVICE,
                exception,
                Map.of("reason", exception.getMessage())
        );
    }

    private ReleaseManagementClientResult toInitiationSuccessResult(InitiateReleaseManagementResponse response) {
        Map<String, Object> payload = objectMapper.convertValue(response, Map.class);
        String releaseVersion = response.getReleaseVersion();
        Object pipelineId = response.getDeployment() != null ? response.getDeployment().get("pipelineId") : null;

        return ReleaseManagementClientResult.builder()
                .outcome(ReleaseManagementClientOutcome.SUCCESS)
                .message(BotMessageCatalog.releaseInitiatedMessage(releaseVersion, pipelineId))
                .payload(payload)
                .build();
    }

    private ReleaseStatusClientResult toStatusSuccessResult(ReleaseStatusManagementResponse response) {
        return ReleaseStatusClientResult.builder()
                .outcome(ReleaseManagementClientOutcome.SUCCESS)
                .message(BotMessageCatalog.releaseStatusMessage(response.getReleaseVersion(), response.getStatus()))
                .releaseStatus(response)
                .payload(objectMapper.convertValue(response, Map.class))
                .build();
    }

    private ReleaseManagementClientResult toInitiationErrorResult(
            HttpStatusCode status,
            ReleaseManagementErrorResponse error
    ) {
        return ReleaseManagementClientResult.builder()
                .outcome(resolveOutcome(status, error))
                .message(UserFacingMessageResolver.releaseManagementMessage(INITIATE_RELEASE, status, error))
                .errorCode(error.getCode())
                .httpStatus(status.value())
                .payload(buildErrorPayload(status, error))
                .build();
    }

    private ReleaseStatusClientResult toStatusErrorResult(HttpStatusCode status, ReleaseManagementErrorResponse error) {
        return ReleaseStatusClientResult.builder()
                .outcome(resolveOutcome(status, error))
                .message(UserFacingMessageResolver.releaseManagementMessage(GET_RELEASE_STATUS, status, error))
                .errorCode(error.getCode())
                .httpStatus(status.value())
                .payload(buildErrorPayload(status, error))
                .build();
    }

    private Map<String, Object> buildErrorPayload(HttpStatusCode status, ReleaseManagementErrorResponse error) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("httpStatus", status.value());
        if (error.getCode() != null) {
            payload.put("errorCode", error.getCode());
        }
        if (error.getDetails() != null) {
            payload.put("details", error.getDetails());
        }
        return payload;
    }

    private ReleaseManagementClientOutcome resolveOutcome(HttpStatusCode status, ReleaseManagementErrorResponse error) {
        return isUserActionRequired(status, error)
                ? ReleaseManagementClientOutcome.USER_ACTION_REQUIRED
                : ReleaseManagementClientOutcome.FAILURE;
    }

    private boolean isUserActionRequired(HttpStatusCode status, ReleaseManagementErrorResponse error) {
        if (status.value() == 401 || status.value() == 403 || status.value() == 428) {
            return true;
        }
        if (error.getCode() == null) {
            return false;
        }
        return intentProcessorProperties.getUserActionRequiredErrorCodes().stream()
                .map(code -> code.toUpperCase(Locale.ROOT))
                .anyMatch(code -> code.equals(error.getCode().toUpperCase(Locale.ROOT)));
    }
}
