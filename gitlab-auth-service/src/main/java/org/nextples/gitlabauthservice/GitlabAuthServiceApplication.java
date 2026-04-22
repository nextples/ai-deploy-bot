package org.nextples.gitlabauthservice;

import org.nextples.gitlabauthservice.config.GitlabAuthProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(GitlabAuthProperties.class)
public class GitlabAuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GitlabAuthServiceApplication.class, args);
    }
}
