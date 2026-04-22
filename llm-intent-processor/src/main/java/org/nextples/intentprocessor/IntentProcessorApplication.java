package org.nextples.intentprocessor;

import org.nextples.intentprocessor.config.IntentProcessorProperties;
import org.nextples.intentprocessor.config.GitlabAuthClientProperties;
import org.nextples.intentprocessor.config.ReleaseManagementClientProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.retry.annotation.EnableRetry;

@EnableRetry
@SpringBootApplication
@EnableConfigurationProperties({
        IntentProcessorProperties.class,
        ReleaseManagementClientProperties.class,
        GitlabAuthClientProperties.class
})
public class IntentProcessorApplication {
    public static void main(String[] args) {
        SpringApplication.run(IntentProcessorApplication.class, args);
    }
}
