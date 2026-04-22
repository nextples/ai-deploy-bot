package org.nextples.intentprocessor.service.llm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.dto.LlmRequest;
import org.nextples.intentprocessor.dto.LlmResponse;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.model.NluResult;

class LlmNluServiceTest {

    private LlmProvider llmProvider;
    private PromptBuilder promptBuilder;
    private LlmNluService service;

    @BeforeEach
    void setUp() {
        llmProvider = mock(LlmProvider.class);
        promptBuilder = mock(PromptBuilder.class);
        when(promptBuilder.buildIntentClassificationPrompt()).thenReturn("prompt");
        service = new LlmNluService(llmProvider, new ObjectMapper(), promptBuilder, new RuleBasedNluService());
    }

    @Test
    void shouldFallbackToRuleBasedParsingWhenLlmIsUnavailable() {
        ProcessingRequest request = new ProcessingRequest();
        request.setText("сделай релиз последней версии на тест");

        when(llmProvider.complete(LlmRequest.builder()
                .prompt("prompt")
                .message(request.getText())
                .build())).thenReturn(LlmResponse.error("Authentication failed"));

        NluResult result = service.recognize(request);

        assertThat(result.getIntent()).isEqualTo("INITIATE_RELEASE");
        assertThat(result.getArguments())
                .containsEntry("targetEnvironment", "test")
                .containsEntry("sourceMode", "DEFAULT_BRANCHES");
    }
}
