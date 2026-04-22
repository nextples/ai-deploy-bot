package org.nextples.intentprocessor.service.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.net.ssl.SSLException;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.ErrorMessageCatalog;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.dto.LlmRequest;
import org.nextples.intentprocessor.dto.LlmResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Slf4j
@Component
public class GigaChatProvider extends AbstractLlmProvider {

    private static final String AUTH_URL = "https://ngw.devices.sberbank.ru:9443/api/v2/oauth";

    @Value("${gigachat.api-key:}")
    private String apiKey;

    @Value("${gigachat.scope:GIGACHAT_API_PERS}")
    private String scope;

    @Value("${gigachat.model:GigaChat}")
    private String model;

    @Value("${gigachat.api-url:https://gigachat.devices.sberbank.ru/api/v1}")
    private String apiUrl;

    private WebClient webClient;
    private String accessToken;
    private long tokenExpiry;

    public GigaChatProvider(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @PostConstruct
    public void init() {
        try {
            this.webClient = WebClient.builder()
                    .clientConnector(new ReactorClientHttpConnector(createHttpClient()))
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build();

            if (apiKey != null && !apiKey.isEmpty()) {
                log.info(LogMessageCatalog.GIGACHAT_CONFIGURED);
                authenticate();
            } else {
                log.warn(LogMessageCatalog.GIGACHAT_DISABLED);
            }
        } catch (Exception exception) {
            log.error(LogMessageCatalog.GIGACHAT_INIT_FAILED, exception);
        }
    }

    private HttpClient createHttpClient() {
        return HttpClient.create()
                .responseTimeout(Duration.ofSeconds(60))
                .secure(ssl -> {
                    try {
                        ssl.sslContext(SslContextBuilder.forClient()
                                .trustManager(InsecureTrustManagerFactory.INSTANCE)
                                .build());
                    } catch (SSLException exception) {
                        throw new RuntimeException(ErrorMessageCatalog.FAILED_TO_CREATE_SSL_CONTEXT, exception);
                    }
                });
    }

    private void authenticate() {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.post()
                    .uri(AUTH_URL)
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + apiKey)
                    .header("RqUID", UUID.randomUUID().toString())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .bodyValue("scope=" + scope)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block(Duration.ofSeconds(60));

            if (response != null && response.containsKey("access_token")) {
                this.accessToken = (String) response.get("access_token");
                long expiresAt = ((Number) response.getOrDefault("expires_at", 1800)).longValue();
                this.tokenExpiry = expiresAt - 60_000;
                log.info(LogMessageCatalog.GIGACHAT_AUTHENTICATED);
            } else {
                log.error(LogMessageCatalog.GIGACHAT_AUTH_RESPONSE_MISSING_TOKEN);
            }
        } catch (Exception exception) {
            log.error(LogMessageCatalog.GIGACHAT_AUTH_FAILED, exception.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    protected LlmResponse sendLlmRequest(LlmRequest request) {
        if (accessToken == null || System.currentTimeMillis() > tokenExpiry) {
            authenticate();
        }
        if (accessToken == null) {
            return LlmResponse.error(ErrorMessageCatalog.GIGACHAT_AUTHENTICATION_FAILED);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);

        List<Map<String, String>> messages = new ArrayList<>();
        if (request.getPrompt() != null && !request.getPrompt().isEmpty()) {
            messages.add(Map.of("role", "system", "content", request.getPrompt()));
        }
        messages.add(Map.of("role", "user", "content", request.getMessage()));
        body.put("messages", messages);

        Map<String, Object> response = webClient.post()
                .uri(apiUrl + "/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block(Duration.ofSeconds(60));

        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices != null && !choices.isEmpty()) {
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            String content = (String) message.get("content");
            return LlmResponse.builder().content(content).success(true).build();
        }

        return LlmResponse.error(ErrorMessageCatalog.GIGACHAT_EMPTY_RESPONSE);
    }

    @Override
    public boolean isAvailable() {
        return accessToken != null && System.currentTimeMillis() < tokenExpiry;
    }
}
