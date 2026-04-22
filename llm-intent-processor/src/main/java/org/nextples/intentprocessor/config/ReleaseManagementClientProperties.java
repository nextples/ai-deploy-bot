package org.nextples.intentprocessor.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "release-management.client")
public class ReleaseManagementClientProperties {

    private String baseUrl = "http://localhost:8080";
    private String initiatePath = "/api/v1/releases/initiate";
    private String statusByVersionPath = "/api/v1/releases/version/{releaseVersion}/status";
    private String statusByPipelinePath = "/api/v1/releases/pipeline/{pipelineId}/status";
    private int connectTimeoutMs = 3000;
    private int readTimeoutMs = 60000;
}
