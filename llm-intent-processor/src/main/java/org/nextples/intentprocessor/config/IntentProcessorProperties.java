package org.nextples.intentprocessor.config;

import java.util.List;
import lombok.Data;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "intent-processing")
public class IntentProcessorProperties {

    private double confidenceThreshold = 0.7d;
    private String lowConfidenceMessage = BotMessageCatalog.LOW_CONFIDENCE_MESSAGE;
    private int conversationContextTtlHours = 72;
    private List<String> userActionRequiredErrorCodes = List.of(
            "USER_ACTION_REQUIRED",
            "GITLAB_ACCOUNT_LINK_REQUIRED",
            "GITLAB_LINK_REQUIRED"
    );
}
