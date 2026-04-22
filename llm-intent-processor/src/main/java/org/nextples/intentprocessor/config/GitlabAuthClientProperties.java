package org.nextples.intentprocessor.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "gitlab-auth.client")
public class GitlabAuthClientProperties {

    private String baseUrl = "http://localhost:8082";
    private String createLinkPath = "/api/v1/links/create";
    private String unlinkPath = "/api/v1/links/{telegramUserId}";
    private int connectTimeoutMs = 3000;
    private int readTimeoutMs = 10000;
}
