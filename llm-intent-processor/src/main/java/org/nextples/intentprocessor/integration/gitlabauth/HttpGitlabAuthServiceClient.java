package org.nextples.intentprocessor.integration.gitlabauth;

import io.netty.channel.ChannelOption;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.common.util.ErrorMessageCatalog;
import org.nextples.intentprocessor.config.GitlabAuthClientProperties;
import org.nextples.intentprocessor.integration.gitlabauth.dto.CreateLinkGitlabAuthRequest;
import org.nextples.intentprocessor.integration.gitlabauth.dto.CreateLinkGitlabAuthResponse;
import org.nextples.intentprocessor.integration.gitlabauth.dto.GitlabAuthClientResult;
import org.nextples.intentprocessor.integration.gitlabauth.dto.GitlabAuthErrorResponse;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.netty.http.client.HttpClient;

@Component
@RequiredArgsConstructor
public class HttpGitlabAuthServiceClient implements GitlabAuthServiceClient {

    private final GitlabAuthClientProperties properties;

    @Override
    public GitlabAuthClientResult createLink(String telegramUserId, String correlationId) {
        CreateLinkGitlabAuthRequest request = new CreateLinkGitlabAuthRequest();
        request.setTelegramUserId(telegramUserId);

        try {
            return buildClient()
                    .post()
                    .uri(properties.getCreateLinkPath())
                    .bodyValue(request)
                    .exchangeToMono(response -> {
                        HttpStatusCode status = response.statusCode();
                        if (status.is2xxSuccessful()) {
                            return response.bodyToMono(CreateLinkGitlabAuthResponse.class)
                                    .map(this::toResult);
                        }
                        return response.bodyToMono(GitlabAuthErrorResponse.class)
                                .defaultIfEmpty(new GitlabAuthErrorResponse())
                                .map(error -> {
                                    throw new GitlabAuthServiceClientException(
                                            ErrorMessageCatalog.GITLAB_AUTH_SERVICE_RETURNED_ERROR,
                                            null,
                                            toErrorMetadata(status, error)
                                    );
                                });
                    })
                    .block(Duration.ofMillis(properties.getReadTimeoutMs()));
        } catch (WebClientRequestException exception) {
            throw new GitlabAuthServiceClientException(
                    ErrorMessageCatalog.FAILED_TO_CALL_GITLAB_AUTH_SERVICE,
                    exception,
                    Map.of("reason", exception.getMessage(), "correlationId", correlationId)
            );
        }
    }

    private WebClient buildClient() {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, properties.getConnectTimeoutMs())
                .responseTimeout(Duration.ofMillis(properties.getReadTimeoutMs()));

        return WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    private GitlabAuthClientResult toResult(CreateLinkGitlabAuthResponse response) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("linkRequestId", response.getLinkRequestId());
        metadata.put("linkStatus", response.getStatus());
        return GitlabAuthClientResult.builder()
                .message(BotMessageCatalog.GITLAB_LINK_MESSAGE)
                .url(response.getLinkUrl())
                .metadata(metadata)
                .build();
    }

    private Map<String, Object> toErrorMetadata(HttpStatusCode status, GitlabAuthErrorResponse error) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("httpStatus", status.value());
        if (error.getCode() != null) {
            metadata.put("errorCode", error.getCode());
        }
        if (error.getMessage() != null) {
            metadata.put("errorMessage", error.getMessage());
        }
        if (error.getDetails() != null) {
            metadata.put("details", error.getDetails());
        }
        return metadata;
    }
}
