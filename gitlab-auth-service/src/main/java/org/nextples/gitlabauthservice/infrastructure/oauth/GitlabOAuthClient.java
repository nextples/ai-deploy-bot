package org.nextples.gitlabauthservice.infrastructure.oauth;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.nextples.gitlabauthservice.config.GitlabAuthProperties;
import org.nextples.gitlabauthservice.domain.exception.OAuthClientException;
import org.nextples.gitlabauthservice.domain.model.GitlabOAuthTokenBundle;
import org.nextples.gitlabauthservice.infrastructure.oauth.dto.GitlabOAuthTokenResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GitlabOAuthClient {

    private final RestClient restClient;
    private final GitlabAuthProperties properties;

    public GitlabOAuthClient(@Qualifier("gitlabOAuthRestClient") RestClient restClient, GitlabAuthProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    public String buildAuthorizeUrl(String state) {
        GitlabAuthProperties.OAuth oauth = properties.getOauth();
        return oauth.getGitlabBaseUrl()
                + "/oauth/authorize?response_type=code&client_id=" + encode(oauth.getClientId())
                + "&redirect_uri=" + encode(oauth.getRedirectUri())
                + "&scope=" + encode(oauth.getScopes())
                + "&state=" + encode(state);
    }

    public GitlabOAuthTokenBundle exchangeCode(String code) {
        return toBundle(postTokenRequest(formDataForCode(code)));
    }

    public GitlabOAuthTokenBundle refresh(String refreshToken) {
        return toBundle(postTokenRequest(formDataForRefresh(refreshToken)));
    }

    private GitlabOAuthTokenResponse postTokenRequest(MultiValueMap<String, String> formData) {
        try {
            return restClient.post()
                    .uri("/oauth/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formData)
                    .retrieve()
                    .body(GitlabOAuthTokenResponse.class);
        } catch (RestClientException exception) {
            throw new OAuthClientException("GitLab OAuth token request failed", exception);
        }
    }

    private MultiValueMap<String, String> formDataForCode(String code) {
        GitlabAuthProperties.OAuth oauth = properties.getOauth();
        LinkedMultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "authorization_code");
        formData.add("code", code);
        formData.add("client_id", oauth.getClientId());
        formData.add("client_secret", oauth.getClientSecret());
        formData.add("redirect_uri", oauth.getRedirectUri());
        return formData;
    }

    private MultiValueMap<String, String> formDataForRefresh(String refreshToken) {
        GitlabAuthProperties.OAuth oauth = properties.getOauth();
        LinkedMultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "refresh_token");
        formData.add("refresh_token", refreshToken);
        formData.add("client_id", oauth.getClientId());
        formData.add("client_secret", oauth.getClientSecret());
        formData.add("redirect_uri", oauth.getRedirectUri());
        return formData;
    }

    private GitlabOAuthTokenBundle toBundle(GitlabOAuthTokenResponse response) {
        if (response == null || !StringUtils.hasText(response.getAccessToken())) {
            throw new OAuthClientException("GitLab OAuth token response is empty");
        }
        Instant createdAt = response.getCreatedAt() != null
                ? Instant.ofEpochSecond(response.getCreatedAt())
                : Instant.now();
        Instant expiresAt = createdAt.plusSeconds(response.getExpiresIn() != null ? response.getExpiresIn() : 0L);
        return new GitlabOAuthTokenBundle(
                response.getAccessToken(),
                response.getRefreshToken(),
                response.getScope(),
                parseScopes(response.getScope()),
                expiresAt
        );
    }

    private Set<String> parseScopes(String scopeRaw) {
        if (!StringUtils.hasText(scopeRaw)) {
            return Set.of();
        }
        return Arrays.stream(scopeRaw.trim().split("\\s+"))
                .filter(StringUtils::hasText)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private String encode(String rawValue) {
        return URLEncoder.encode(rawValue, StandardCharsets.UTF_8);
    }
}
