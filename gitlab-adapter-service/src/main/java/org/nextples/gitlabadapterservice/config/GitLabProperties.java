package org.nextples.gitlabadapterservice.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "gitlab-adapter.gitlab")
public class GitLabProperties {

    public enum SystemAuthMode {
        GROUP_TOKEN,
        PROJECT_TOKEN,
        PERSONAL_TOKEN
    }

    @NotBlank
    private String baseUrl;

    @NotBlank
    private String systemToken;

    @NotBlank
    private String infrastructureProjectIdOrPath;

    @NotBlank
    private String defaultRef = "master";

    private String webhookSecret;

    @Min(1)
    private int connectTimeoutMs = 3000;

    @Min(1)
    private int readTimeoutMs = 30000;

    private SystemAuthMode systemAuthMode = SystemAuthMode.PERSONAL_TOKEN;

    private Map<String, String> projectTokens = new LinkedHashMap<>();

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getSystemToken() {
        return systemToken;
    }

    public void setSystemToken(String systemToken) {
        this.systemToken = systemToken;
    }

    public String getInfrastructureProjectIdOrPath() {
        return infrastructureProjectIdOrPath;
    }

    public void setInfrastructureProjectIdOrPath(String infrastructureProjectIdOrPath) {
        this.infrastructureProjectIdOrPath = infrastructureProjectIdOrPath;
    }

    public String getDefaultRef() {
        return defaultRef;
    }

    public void setDefaultRef(String defaultRef) {
        this.defaultRef = defaultRef;
    }

    public String getWebhookSecret() {
        return webhookSecret;
    }

    public void setWebhookSecret(String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public void setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }

    public SystemAuthMode getSystemAuthMode() {
        return systemAuthMode;
    }

    public void setSystemAuthMode(SystemAuthMode systemAuthMode) {
        this.systemAuthMode = systemAuthMode;
    }

    public Map<String, String> getProjectTokens() {
        return projectTokens;
    }

    public void setProjectTokens(Map<String, String> projectTokens) {
        this.projectTokens = projectTokens;
    }
}
