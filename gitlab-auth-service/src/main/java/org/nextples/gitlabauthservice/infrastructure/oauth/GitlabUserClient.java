package org.nextples.gitlabauthservice.infrastructure.oauth;

import org.nextples.gitlabauthservice.domain.exception.OAuthClientException;
import org.nextples.gitlabauthservice.domain.model.GitlabUserProfile;
import org.nextples.gitlabauthservice.infrastructure.oauth.dto.GitlabUserResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GitlabUserClient {

    private final RestClient restClient;

    public GitlabUserClient(@Qualifier("gitlabUserRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public GitlabUserProfile getCurrentUser(String accessToken) {
        try {
            GitlabUserResponse response = restClient.get()
                    .uri("/api/v4/user")
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(GitlabUserResponse.class);
            if (response == null || response.getId() == null) {
                throw new OAuthClientException("GitLab user profile response is empty");
            }
            return new GitlabUserProfile(response.getId(), response.getUsername(), response.getName());
        } catch (RestClientException exception) {
            throw new OAuthClientException("GitLab user profile request failed", exception);
        }
    }
}
