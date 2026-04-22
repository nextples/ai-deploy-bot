package org.nextples.telegramadapterservice.common.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class BotMessageCatalog {

    public static final String EMPTY_TEXT_MESSAGE =
            "Сейчас поддерживаются только непустые текстовые сообщения.";
    public static final String DOWNSTREAM_ERROR_MESSAGE =
            "Не удалось обработать сообщение. Попробуйте позже.";
    public static final String COMMAND_EXECUTED = "Команда выполнена.";
    public static final String COMMAND_REJECTED = "Команда распознана, но отклонена.";
    public static final String COMMAND_FAILED = "Не удалось выполнить команду.";
    public static final String COMMAND_NOT_RECOGNIZED =
            "Команда не распознана. Используйте /start или /help.";
    public static final String USER_ACTION_REQUIRED = "Нужно выполнить дополнительное действие.";
    public static final String COPY_LINK_HINT = "Если ссылка не открывается, скопируйте ее:";
    public static final String OPEN_GITLAB_LINK = "Открыть страницу привязки GitLab";
    public static final String OPEN_LINK = "Открыть ссылку";
    public static final Map<String, String> RESPONSE_METADATA_LABELS = buildResponseMetadataLabels();

    private BotMessageCatalog() {
    }

    private static Map<String, String> buildResponseMetadataLabels() {
        Map<String, String> labels = new LinkedHashMap<>();
        labels.put("releaseVersion", "Release");
        labels.put("pipelineId", "Pipeline ID");
        labels.put("deploymentId", "Deployment ID");
        labels.put("releaseId", "Release ID");
        labels.put("linkRequestId", "Link request ID");
        return Collections.unmodifiableMap(labels);
    }
}
