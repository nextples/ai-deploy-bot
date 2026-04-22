package org.nextples.telegramadapterservice.config;

import java.time.Duration;
import java.net.http.HttpClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    RestClient telegramRestClient(TelegramBotProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getApiBaseUrl())
                .requestFactory(createRequestFactory(properties.getConnectTimeoutMs(), properties.getReadTimeoutMs()))
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    @Qualifier("telegramPollingRestClient")
    RestClient telegramPollingRestClient(TelegramBotProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getApiBaseUrl())
                .requestFactory(createRequestFactory(
                        properties.getConnectTimeoutMs(),
                        resolvePollingReadTimeoutMs(properties)
                ))
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    RestClient intentProcessorRestClient(IntentProcessorClientProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .requestFactory(createRequestFactory(properties.getConnectTimeoutMs(), properties.getReadTimeoutMs()))
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    private ClientHttpRequestFactory createRequestFactory(int connectTimeoutMs, int readTimeoutMs) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(connectTimeoutMs))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return requestFactory;
    }

    private int resolvePollingReadTimeoutMs(TelegramBotProperties properties) {
        long pollingTimeoutMs = (long) properties.getPolling().getTimeoutSeconds() * 1000L;
        long bufferedTimeoutMs = pollingTimeoutMs + 5000L;
        long effectiveTimeoutMs = Math.max(properties.getReadTimeoutMs(), bufferedTimeoutMs);
        return Math.toIntExact(effectiveTimeoutMs);
    }
}
