package org.nextples.gitlabadapterservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GitlabAdapterApplication {

    public static void main(String[] args) {
        SpringApplication.run(GitlabAdapterApplication.class, args);
    }
}
