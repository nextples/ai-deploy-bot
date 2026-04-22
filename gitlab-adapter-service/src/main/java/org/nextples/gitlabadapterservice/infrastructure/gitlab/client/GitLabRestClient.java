package org.nextples.gitlabadapterservice.infrastructure.gitlab.client;

import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.common.util.MessageCatalog;
import org.nextples.gitlabadapterservice.domain.model.GitLabRequestContext;
import org.nextples.gitlabadapterservice.domain.model.ResolvedGitLabAuthentication;
import org.nextples.gitlabadapterservice.domain.exception.GitLabClientException;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabCreatePipelineRequest;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabJobResponse;
import org.nextples.gitlabadapterservice.infrastructure.gitlab.dto.GitLabPipelineResponse;
import org.nextples.gitlabadapterservice.application.service.GitLabAuthenticationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GitLabRestClient {

    private final RestClient gitLabRestClient;
    private final ObjectMapper objectMapper;
    private final GitLabAuthenticationService gitLabAuthenticationService;

    public GitLabRestClient(
            @Qualifier("gitLabApiRestClient") RestClient gitLabRestClient,
            ObjectMapper objectMapper,
            GitLabAuthenticationService gitLabAuthenticationService
    ) {
        this.gitLabRestClient = gitLabRestClient;
        this.objectMapper = objectMapper;
        this.gitLabAuthenticationService = gitLabAuthenticationService;
    }

    public GitLabPipelineResponse createPipeline(String projectIdOrPath, GitLabCreatePipelineRequest request, GitLabRequestContext requestContext) {
        return execute(() ->
                gitLabRestClient
                        .post()
                        .uri(uriBuilder -> uriBuilder
                                .pathSegment("api", "v4", "projects", projectIdOrPath, "pipeline")
                                .queryParam("ref", request.getRef())
                                .build())
                        .headers(headers -> applyAuthentication(headers, projectIdOrPath, requestContext))
                        .body(request.toRequestBody())
                        .retrieve()
                        .body(GitLabPipelineResponse.class)
        );
    }

    public GitLabPipelineResponse getPipeline(String projectIdOrPath, long pipelineId, GitLabRequestContext requestContext) {
        return execute(() ->
                gitLabRestClient
                        .get()
                        .uri(uriBuilder -> uriBuilder
                                .pathSegment("api", "v4", "projects", projectIdOrPath, "pipelines", String.valueOf(pipelineId))
                                .build())
                        .headers(headers -> applyAuthentication(headers, projectIdOrPath, requestContext))
                        .retrieve()
                        .body(GitLabPipelineResponse.class)
        );
    }

    public List<GitLabJobResponse> getPipelineJobs(String projectIdOrPath, long pipelineId, GitLabRequestContext requestContext) {
        GitLabJobResponse[] response = execute(() ->
                gitLabRestClient
                        .get()
                        .uri(uriBuilder -> uriBuilder
                                .pathSegment("api", "v4", "projects", projectIdOrPath, "pipelines", String.valueOf(pipelineId), "jobs")
                                .queryParam("per_page", 100)
                                .build())
                        .headers(headers -> applyAuthentication(headers, projectIdOrPath, requestContext))
                        .retrieve()
                        .body(GitLabJobResponse[].class)
        );
        return response == null ? List.of() : Arrays.asList(response);
    }

    public String getJobTrace(String projectIdOrPath, long jobId, GitLabRequestContext requestContext) {
        return execute(() ->
                gitLabRestClient
                        .get()
                        .uri(uriBuilder -> uriBuilder
                                .pathSegment("api", "v4", "projects", projectIdOrPath, "jobs", String.valueOf(jobId), "trace")
                                .build())
                        .headers(headers -> applyAuthentication(headers, projectIdOrPath, requestContext))
                        .accept(MediaType.TEXT_PLAIN)
                        .retrieve()
                        .body(String.class)
        );
    }

    public String getLatestSuccessfulJobArtifact(
            String projectIdOrPath,
            String ref,
            String jobName,
            String artifactPath,
            GitLabRequestContext requestContext
    ) {
        return execute(() ->
                gitLabRestClient
                        .get()
                        .uri(uriBuilder -> uriBuilder
                                .pathSegment("api", "v4", "projects", projectIdOrPath, "jobs", "artifacts", ref, "raw")
                                .pathSegment(artifactPath.split("/"))
                                .queryParam("job", jobName)
                                .build())
                        .headers(headers -> applyAuthentication(headers, projectIdOrPath, requestContext))
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(String.class)
        );
    }

    private void applyAuthentication(org.springframework.http.HttpHeaders headers, String projectIdOrPath, GitLabRequestContext requestContext) {
        ResolvedGitLabAuthentication authentication = gitLabAuthenticationService.resolve(requestContext, projectIdOrPath);
        headers.set(authentication.headerName(), authentication.headerValue());
    }

    private <T> T execute(Supplier<T> operation) {
        try {
            return operation.get();
        } catch (HttpStatusCodeException exception) {
            throw mapHttpException(exception);
        } catch (ResourceAccessException exception) {
            throw mapResourceAccessException(exception);
        } catch (RestClientException exception) {
            throw new GitLabClientException(
                    ErrorCodes.GITLAB_SERVER_ERROR,
                    MessageCatalog.GITLAB_SERVER_ERROR,
                    MessageCatalog.GITLAB_RESPONSE_UNREADABLE,
                    HttpStatus.BAD_GATEWAY
            );
        }
    }

    private GitLabClientException mapHttpException(HttpStatusCodeException exception) {
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode().value());
        String details = extractErrorDetails(exception.getResponseBodyAsString(StandardCharsets.UTF_8));
        if (status == null) {
            return new GitLabClientException(
                    ErrorCodes.GITLAB_SERVER_ERROR,
                    MessageCatalog.GITLAB_SERVER_ERROR,
                    details,
                    HttpStatus.BAD_GATEWAY
            );
        }
        return switch (status) {
            case BAD_REQUEST -> new GitLabClientException(
                    ErrorCodes.BAD_REQUEST_TO_GITLAB,
                    MessageCatalog.GITLAB_BAD_REQUEST,
                    details,
                    HttpStatus.BAD_REQUEST
            );
            case UNAUTHORIZED -> new GitLabClientException(
                    ErrorCodes.GITLAB_UNAUTHORIZED,
                    MessageCatalog.GITLAB_UNAUTHORIZED,
                    details,
                    HttpStatus.UNAUTHORIZED
            );
            case FORBIDDEN -> new GitLabClientException(
                    ErrorCodes.GITLAB_FORBIDDEN,
                    MessageCatalog.GITLAB_FORBIDDEN,
                    details,
                    HttpStatus.FORBIDDEN
            );
            case NOT_FOUND -> new GitLabClientException(
                    ErrorCodes.GITLAB_RESOURCE_NOT_FOUND,
                    MessageCatalog.GITLAB_RESOURCE_NOT_FOUND,
                    details,
                    HttpStatus.NOT_FOUND
            );
            case UNPROCESSABLE_ENTITY -> new GitLabClientException(
                    ErrorCodes.GITLAB_VALIDATION_ERROR,
                    MessageCatalog.GITLAB_VALIDATION_ERROR,
                    details,
                    HttpStatus.UNPROCESSABLE_ENTITY
            );
            default -> new GitLabClientException(
                    ErrorCodes.GITLAB_SERVER_ERROR,
                    MessageCatalog.GITLAB_SERVER_ERROR,
                    details,
                    HttpStatus.BAD_GATEWAY
            );
        };
    }

    private GitLabClientException mapResourceAccessException(ResourceAccessException exception) {
        Throwable rootCause = exception.getMostSpecificCause();
        if (rootCause instanceof SocketTimeoutException) {
            return new GitLabClientException(
                    ErrorCodes.GITLAB_TIMEOUT,
                    MessageCatalog.GITLAB_TIMEOUT,
                    rootCause.getMessage(),
                    HttpStatus.GATEWAY_TIMEOUT
            );
        }
        return new GitLabClientException(
                ErrorCodes.GITLAB_SERVER_ERROR,
                MessageCatalog.GITLAB_SERVER_ERROR,
                rootCause.getMessage(),
                HttpStatus.BAD_GATEWAY
        );
    }

    private String extractErrorDetails(String body) {
        if (!StringUtils.hasText(body)) {
            return MessageCatalog.GITLAB_RESPONSE_UNREADABLE;
        }
        try {
            JsonNode rootNode = objectMapper.readTree(body);
            JsonNode messageNode = rootNode.get("message");
            if (messageNode == null || messageNode.isNull()) {
                return MessageCatalog.GITLAB_RESPONSE_UNREADABLE;
            }
            if (messageNode.isTextual()) {
                return messageNode.asText();
            }
            if (messageNode.isArray()) {
                List<String> messages = objectMapper.convertValue(
                        messageNode,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)
                );
                return String.join(", ", messages);
            }
            if (messageNode.isObject()) {
                StringBuilder builder = new StringBuilder();
                messageNode.fields().forEachRemaining(entry -> {
                    if (builder.length() > 0) {
                        builder.append("; ");
                    }
                    builder.append(entry.getKey()).append(": ").append(entry.getValue().asText());
                });
                return builder.toString();
            }
        } catch (JsonProcessingException ignored) {
            return body;
        }
        return MessageCatalog.GITLAB_RESPONSE_UNREADABLE;
    }

}
