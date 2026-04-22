package org.nextples.telegramadapterservice.application.service;

import java.util.Map;
import org.nextples.telegramadapterservice.common.util.BotMessageCatalog;
import org.nextples.telegramadapterservice.infrastructure.intent.dto.IntentProcessorResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.HtmlUtils;

@Component
public class TelegramResponseFormatter {

    public String format(IntentProcessorResponse response) {
        String baseMessage = StringUtils.hasText(response.getMessage())
                ? response.getMessage()
                : fallbackMessage(response);

        StringBuilder builder = new StringBuilder(escape(baseMessage));
        appendMetadata(builder, response.getMetadata());
        appendUrl(builder, response);
        return builder.toString();
    }

    private String fallbackMessage(IntentProcessorResponse response) {
        return switch (response.getStatus()) {
            case SUCCESS -> BotMessageCatalog.COMMAND_EXECUTED;
            case REJECTED -> BotMessageCatalog.COMMAND_REJECTED;
            case FAILED -> BotMessageCatalog.COMMAND_FAILED;
            case NOT_RECOGNIZED -> BotMessageCatalog.COMMAND_NOT_RECOGNIZED;
            case USER_ACTION_REQUIRED -> BotMessageCatalog.USER_ACTION_REQUIRED;
        };
    }

    private void appendMetadata(StringBuilder builder, Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return;
        }

        for (Map.Entry<String, String> entry : BotMessageCatalog.RESPONSE_METADATA_LABELS.entrySet()) {
            Object value = metadata.get(entry.getKey());
            if (value != null) {
                builder.append("\n")
                        .append(entry.getValue())
                        .append(": ")
                        .append(escape(value));
            }
        }
    }

    private void appendUrl(StringBuilder builder, IntentProcessorResponse response) {
        if (!StringUtils.hasText(response.getUrl())) {
            return;
        }

        String escapedUrl = escape(response.getUrl());
        builder.append("\n\n<a href=\"")
                .append(escapedUrl)
                .append("\">")
                .append(linkLabel(response))
                .append("</a>")
                .append("\n")
                .append(BotMessageCatalog.COPY_LINK_HINT)
                .append("\n<code>")
                .append(escapedUrl)
                .append("</code>");
    }

    private String linkLabel(IntentProcessorResponse response) {
        if ("LINK_GITLAB".equalsIgnoreCase(response.getCommandType())) {
            return BotMessageCatalog.OPEN_GITLAB_LINK;
        }
        return BotMessageCatalog.OPEN_LINK;
    }

    private String escape(Object value) {
        return HtmlUtils.htmlEscape(String.valueOf(value));
    }
}
