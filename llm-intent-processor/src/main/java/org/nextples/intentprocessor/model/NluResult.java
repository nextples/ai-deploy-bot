package org.nextples.intentprocessor.model;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NluResult {

    private String text;
    private String intent;
    private double confidence;
    private Map<String, String> arguments;
    private List<Map<String, String>> entities;
    private String response;
    private String rawResponse;

    public static NluResult error(String text) {
        return NluResult.builder()
                .text(text)
                .response(BotMessageCatalog.REQUEST_NOT_RECOGNIZED)
                .build();
    }
}
