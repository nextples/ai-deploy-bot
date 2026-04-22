package org.nextples.gitlabauthservice.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "gitlab-auth")
public class GitlabAuthProperties {

    @NotBlank
    private String externalBaseUrl;

    @Valid
    private final OAuth oauth = new OAuth();

    @Valid
    private final Crypto crypto = new Crypto();

    public String getExternalBaseUrl() {
        return externalBaseUrl;
    }

    public void setExternalBaseUrl(String externalBaseUrl) {
        this.externalBaseUrl = externalBaseUrl;
    }

    public OAuth getOauth() {
        return oauth;
    }

    public Crypto getCrypto() {
        return crypto;
    }

    public static class OAuth {

        @NotBlank
        private String gitlabBaseUrl;

        @NotBlank
        private String clientId;

        @NotBlank
        private String clientSecret;

        @NotBlank
        private String redirectUri;

        @NotBlank
        private String scopes = "read_user api";

        @Min(1)
        private int requestTtlMinutes = 15;

        @Min(1)
        private int refreshBeforeSeconds = 300;

        public String getGitlabBaseUrl() {
            return gitlabBaseUrl;
        }

        public void setGitlabBaseUrl(String gitlabBaseUrl) {
            this.gitlabBaseUrl = gitlabBaseUrl;
        }

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }

        public String getClientSecret() {
            return clientSecret;
        }

        public void setClientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
        }

        public String getRedirectUri() {
            return redirectUri;
        }

        public void setRedirectUri(String redirectUri) {
            this.redirectUri = redirectUri;
        }

        public String getScopes() {
            return scopes;
        }

        public void setScopes(String scopes) {
            this.scopes = scopes;
        }

        public int getRequestTtlMinutes() {
            return requestTtlMinutes;
        }

        public void setRequestTtlMinutes(int requestTtlMinutes) {
            this.requestTtlMinutes = requestTtlMinutes;
        }

        public int getRefreshBeforeSeconds() {
            return refreshBeforeSeconds;
        }

        public void setRefreshBeforeSeconds(int refreshBeforeSeconds) {
            this.refreshBeforeSeconds = refreshBeforeSeconds;
        }
    }

    public static class Crypto {

        @NotBlank
        private String encryptionKey;

        public String getEncryptionKey() {
            return encryptionKey;
        }

        public void setEncryptionKey(String encryptionKey) {
            this.encryptionKey = encryptionKey;
        }
    }
}
