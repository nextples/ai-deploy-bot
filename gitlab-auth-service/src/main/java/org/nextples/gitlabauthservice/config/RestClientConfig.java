package org.nextples.gitlabauthservice.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    @Qualifier("gitlabOAuthRestClient")
    RestClient gitlabOAuthRestClient(RestClient.Builder builder, GitlabAuthProperties properties) {
        return builder
                .baseUrl(properties.getOauth().getGitlabBaseUrl())
                .requestFactory(createRequestFactory())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    @Qualifier("gitlabUserRestClient")
    RestClient gitlabUserRestClient(RestClient.Builder builder, GitlabAuthProperties properties) {
        return builder
                .baseUrl(properties.getOauth().getGitlabBaseUrl())
                .requestFactory(createRequestFactory())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    private ClientHttpRequestFactory createRequestFactory() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        return requestFactory;
    }
}
