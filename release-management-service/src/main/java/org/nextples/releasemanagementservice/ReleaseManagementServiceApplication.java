package org.nextples.releasemanagementservice;

import org.nextples.releasemanagementservice.config.ReleaseManagementProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(ReleaseManagementProperties.class)
public class ReleaseManagementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReleaseManagementServiceApplication.class, args);
    }
}
