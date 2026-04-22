package org.nextples.intentprocessor.service.pipeline.dispatch;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IntentCommandRegistry {

    private final Map<String, IntentCommandFactory> factories;

    public IntentCommandFactory get(String intent) {
        return SupportedIntent.from(intent)
                .map(SupportedIntent::name)
                .map(factories::get)
                .orElse(null);
    }
}
