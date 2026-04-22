package org.nextples.gitlabadapterservice.infrastructure.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.domain.exception.GitLabClientException;
import org.nextples.gitlabadapterservice.infrastructure.auth.dto.AuthServiceErrorResponse;
import org.nextples.gitlabadapterservice.infrastructure.auth.dto.ResolveTokenRequest;
import org.nextples.gitlabadapterservice.infrastructure.auth.dto.ResolveTokenResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GitlabAuthServiceClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public GitlabAuthServiceClient(@Qualifier("gitlabAuthRestClient") RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    public ResolveTokenResponse resolveAccessToken(String actorTelegramUserId, List<String> requiredScopes) {
        try {
            return restClient.post()
                    .uri("/api/v1/tokens/resolve")
                    .body(new ResolveTokenRequest(actorTelegramUserId, requiredScopes))
                    .exchange((request, response) -> readResponse(response));
        } catch (GitLabClientException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new GitLabClientException(
                    ErrorCodes.AUTH_SERVICE_UNAVAILABLE,
                    "GitLab auth service is unavailable",
                    exception.getMessage(),
                    HttpStatus.BAD_GATEWAY
            );
        }
    }

    private ResolveTokenResponse readResponse(ClientHttpResponse response) throws IOException {
        String responseBody = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
        HttpStatusCode statusCode = response.getStatusCode();
        if (statusCode.is2xxSuccessful()) {
            return objectMapper.readValue(responseBody, ResolveTokenResponse.class);
        }
        throw mapException(statusCode, responseBody);
    }

    private GitLabClientException mapException(HttpStatusCode statusCode, String responseBody) {
        AuthServiceErrorResponse error = null;
        try {
            error = objectMapper.readValue(responseBody, AuthServiceErrorResponse.class);
        } catch (Exception ignored) {
            // Fall back to the raw response body when auth-service did not return a structured error payload.
        }
        String code = error != null && error.getCode() != null ? error.getCode() : ErrorCodes.AUTH_SERVICE_UNAVAILABLE;
        String message = error != null && error.getMessage() != null ? error.getMessage() : "GitLab auth service request failed";
        String details = error != null && error.getDetails() != null ? error.getDetails() : responseBody;
        HttpStatus status = HttpStatus.resolve(statusCode.value());
        return new GitLabClientException(code, message, details, status != null ? status : HttpStatus.BAD_GATEWAY);
    }
}
