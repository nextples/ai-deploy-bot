package org.nextples.releasemanagementservice.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    @Qualifier("integrationRestClient")
    public RestClient integrationRestClient(RestClient.Builder builder, ReleaseManagementProperties properties) {
        return builder
                .baseUrl(properties.getIntegration().getBaseUrl())
                .requestFactory(createRequestFactory(properties))
                .build();
    }

    private ClientHttpRequestFactory createRequestFactory(ReleaseManagementProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(properties.getIntegration().getConnectTimeoutMs()));
        factory.setReadTimeout(Duration.ofMillis(properties.getIntegration().getReadTimeoutMs()));
        return factory;
    }
}
