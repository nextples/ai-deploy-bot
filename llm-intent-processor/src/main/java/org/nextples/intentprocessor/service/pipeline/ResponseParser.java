package org.nextples.intentprocessor.service.pipeline;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.nextples.intentprocessor.common.util.ErrorMessageCatalog;

public class ResponseParser {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static <T> T parse(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception exception) {
            throw new RuntimeException(ErrorMessageCatalog.failedToParseLlmResponse(exception.getMessage()), exception);
        }
    }
}
