package org.nextples.intentprocessor.service.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.common.util.PromptCatalog;
import org.nextples.intentprocessor.dto.LlmRequest;
import org.nextples.intentprocessor.dto.LlmResponse;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class LlmNluService implements NluService, LlmIntentProvider {

    private final LlmProvider llmProvider;
    private final ObjectMapper objectMapper;
    private final PromptBuilder promptBuilder;
    private final RuleBasedNluService ruleBasedNluService;

    @Override
    public NluResult recognize(ProcessingRequest request) {
        return parse(request.getText(), request.getContext());
    }

    @Override
    public NluResult parse(String text, String context) {
        NluResult llmResult = parseWithLlm(text, context);
        NluResult ruleBasedResult = ruleBasedNluService.parse(text, context);
        if (shouldPreferRuleBased(llmResult, ruleBasedResult)) {
            log.info(LogMessageCatalog.USING_RULE_BASED_FALLBACK, text);
            return ruleBasedResult;
        }
        return llmResult;
    }

    private NluResult parseWithLlm(String text, String context) {
        try {
            LlmRequest request = LlmRequest.builder()
                    .prompt(promptBuilder.buildIntentClassificationPrompt())
                    .message(buildUserMessage(text, context))
                    .build();

            LlmResponse response = llmProvider.complete(request);
            if (!response.isSuccess()) {
                return NluResult.error(text);
            }

            String json = extractJson(response.getContent());
            NluResult result = objectMapper.readValue(json, NluResult.class);
            result.setText(text);
            result.setRawResponse(response.getContent());
            return result;
        } catch (Exception exception) {
            log.error(LogMessageCatalog.NLU_PARSE_FAILED, text, exception.getMessage());
            return NluResult.error(text);
        }
    }

    private boolean shouldPreferRuleBased(NluResult llmResult, NluResult ruleBasedResult) {
        if (!hasSupportedIntent(ruleBasedResult)) {
            return false;
        }
        if (!hasSupportedIntent(llmResult)) {
            return true;
        }
        return isReleaseWithoutEnvironment(llmResult) && !isReleaseWithoutEnvironment(ruleBasedResult);
    }

    private boolean hasSupportedIntent(NluResult result) {
        return result != null && SupportedIntent.from(result.getIntent()).isPresent();
    }

    private boolean isReleaseWithoutEnvironment(NluResult result) {
        if (result == null || !"INITIATE_RELEASE".equals(result.getIntent()) || result.getArguments() == null) {
            return false;
        }
        return !StringUtils.hasText(result.getArguments().get("targetEnvironment"))
                && !StringUtils.hasText(result.getArguments().get("environment"));
    }

    private String extractJson(String content) {
        int start = content.indexOf('{');
        int end = content.lastIndexOf('}');
        return (start != -1 && end > start) ? content.substring(start, end + 1) : content;
    }

    private String buildUserMessage(String text, String context) {
        if (!StringUtils.hasText(context)) {
            return text;
        }
        return PromptCatalog.NLU_MESSAGE_WITH_CONTEXT_TEMPLATE.formatted(context, text);
    }
}
