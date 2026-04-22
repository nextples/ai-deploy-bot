package org.nextples.releasemanagementservice.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "release")
public class ReleaseManagementProperties {

    @Valid
    private Integration integration = new Integration();

    @Valid
    private Infrastructure infrastructure = new Infrastructure();

    @Valid
    private Polling polling = new Polling();

    @NotEmpty
    private Map<String, ServiceConfig> serviceConfigs = new LinkedHashMap<>();

    @Getter
    @Setter
    public static class Integration {

        @NotBlank
        private String baseUrl;

        @Min(1)
        private int connectTimeoutMs = 3000;

        @Min(1)
        private int readTimeoutMs = 30000;
    }

    @Getter
    @Setter
    public static class Infrastructure {

        @NotBlank
        private String deployRef = "master";
    }

    @Getter
    @Setter
    public static class Polling {

        private boolean enabled;

        @Min(1)
        private long fixedDelayMs = 10000;

        @Min(0)
        private long initialDelayMs = 5000;

        @Min(1)
        private int batchSize = 20;
    }

    @Getter
    @Setter
    public static class ServiceConfig {

        @NotBlank
        private String serviceKey;

        @NotBlank
        private String projectIdOrPath;

        @NotBlank
        private String ref = "master";

        @NotBlank
        private String jobName;
    }
}
