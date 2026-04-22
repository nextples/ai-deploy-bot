package org.nextples.intentprocessor.service.llm;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.common.util.PromptCatalog;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.nextples.intentprocessor.service.pipeline.IntentDesc;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PromptBuilder {

    private static final String BASE_PACKAGE = "org.nextples.intentprocessor";

    private List<IntentDesc> discoveredIntents;

    @PostConstruct
    public void init() {
        discoveredIntents = scanIntentDescriptions();
        log.info(LogMessageCatalog.DISCOVERED_SUPPORTED_INTENTS, discoveredIntents.stream().map(IntentDesc::intent).toList());
    }

    public String buildIntentClassificationPrompt() {
        return PromptCatalog.INTENT_CLASSIFICATION_PROMPT_TEMPLATE.formatted(buildIntentsBlock());
    }

    private String buildIntentsBlock() {
        Map<String, String> lines = new LinkedHashMap<>();
        for (IntentDesc meta : discoveredIntents) {
            String line = "- " + meta.intent() + ": " + meta.description();
            if (!meta.entitiesHint().isBlank()) {
                line += "\n  " + meta.entitiesHint().strip().replace("\n", "\n  ");
            }
            lines.put(meta.intent(), line);
        }
        return String.join("\n", lines.values());
    }

    private List<IntentDesc> scanIntentDescriptions() {
        List<IntentDesc> result = new ArrayList<>();
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(IntentDesc.class));

        for (BeanDefinition beanDefinition : scanner.findCandidateComponents(BASE_PACKAGE)) {
            try {
                Class<?> clazz = Class.forName(beanDefinition.getBeanClassName());
                IntentDesc desc = clazz.getAnnotation(IntentDesc.class);
                if (desc != null && SupportedIntent.from(desc.intent()).isPresent()) {
                    result.add(desc);
                }
            } catch (ClassNotFoundException exception) {
                log.warn(LogMessageCatalog.COULD_NOT_LOAD_CLASS, beanDefinition.getBeanClassName());
            }
        }

        return result;
    }
}
