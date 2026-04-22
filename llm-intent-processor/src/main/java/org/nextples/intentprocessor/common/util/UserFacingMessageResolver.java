package org.nextples.intentprocessor.common.util;

import jakarta.validation.ConstraintViolation;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementErrorResponse;
import org.nextples.intentprocessor.service.pipeline.commands.AbstractIntentCommand;
import org.springframework.http.HttpStatusCode;
import org.springframework.util.StringUtils;

public final class UserFacingMessageResolver {

    private static final String INITIATE_RELEASE = "INITIATE_RELEASE";
    private static final String GET_RELEASE_STATUS = "GET_RELEASE_STATUS";
    private static final String GITLAB_UNLINK_ALREADY_DONE_MESSAGE =
            "GitLab-\u0430\u043a\u043a\u0430\u0443\u043d\u0442 \u0443\u0436\u0435 \u043d\u0435 \u043f\u0440\u0438\u0432\u044f\u0437\u0430\u043d.";
    private static final String GITLAB_UNLINK_FAILED_MESSAGE =
            "\u0421\u0435\u0439\u0447\u0430\u0441 \u043d\u0435 \u043f\u043e\u043b\u0443\u0447\u0430\u0435\u0442\u0441\u044f \u043e\u0442\u0432\u044f\u0437\u0430\u0442\u044c GitLab. \u041f\u043e\u043f\u0440\u043e\u0431\u0443\u0439\u0442\u0435 \u0447\u0443\u0442\u044c \u043f\u043e\u0437\u0436\u0435.";
    private static final Set<String> LINK_REQUIRED_CODES = Set.of(
            "USER_ACTION_REQUIRED",
            "GITLAB_ACCOUNT_LINK_REQUIRED",
            "GITLAB_LINK_REQUIRED",
            "REAUTH_REQUIRED",
            "INSUFFICIENT_SCOPE"
    );

    private UserFacingMessageResolver() {
    }

    public static String validationMessage(
            AbstractIntentCommand command,
            Set<ConstraintViolation<AbstractIntentCommand>> violations
    ) {
        if (violations == null || violations.isEmpty() || command == null) {
            return BotMessageCatalog.GENERIC_VALIDATION_FAILED;
        }

        if (INITIATE_RELEASE.equals(command.getCommandType()) && hasViolation(violations, "targetEnvironment")) {
            return BotMessageCatalog.RELEASE_ENVIRONMENT_REQUIRED;
        }

        if (GET_RELEASE_STATUS.equals(command.getCommandType())) {
            return BotMessageCatalog.RELEASE_STATUS_REFERENCE_REQUIRED;
        }

        return BotMessageCatalog.GENERIC_VALIDATION_FAILED;
    }

    public static String releaseManagementMessage(
            String commandType,
            HttpStatusCode status,
            ReleaseManagementErrorResponse error
    ) {
        String errorCode = normalizeCode(error != null ? error.getCode() : null);
        if (isLinkRequired(errorCode, status)) {
            return BotMessageCatalog.GITLAB_LINK_REQUIRED;
        }

        if (GET_RELEASE_STATUS.equals(commandType)) {
            return releaseStatusMessage(errorCode, status);
        }

        return releaseInitiationMessage(errorCode, status);
    }

    public static String gitlabAuthMessage(Map<String, Object> metadata) {
        String errorCode = normalizeCode(asString(metadata.get("errorCode")));
        if ("LINK_REQUEST_EXPIRED".equals(errorCode)) {
            return BotMessageCatalog.GITLAB_LINK_EXPIRED;
        }
        if ("LINK_REQUEST_NOT_FOUND".equals(errorCode) || "BAD_REQUEST".equals(errorCode)) {
            return BotMessageCatalog.GITLAB_LINK_RETRY;
        }
        if (LINK_REQUIRED_CODES.contains(errorCode)) {
            return BotMessageCatalog.GITLAB_LINK_REQUIRED;
        }
        return BotMessageCatalog.GITLAB_LINK_PREPARATION_FAILED;
    }

    public static String gitlabUnlinkMessage(Map<String, Object> metadata) {
        if (isGitlabAlreadyUnlinked(metadata)) {
            return GITLAB_UNLINK_ALREADY_DONE_MESSAGE;
        }
        return GITLAB_UNLINK_FAILED_MESSAGE;
    }

    public static boolean isGitlabAlreadyUnlinked(Map<String, Object> metadata) {
        String errorCode = normalizeCode(asString(metadata.get("errorCode")));
        Object httpStatus = metadata.get("httpStatus");
        return "NOT_LINKED".equals(errorCode)
                || "LINK_NOT_FOUND".equals(errorCode)
                || Integer.valueOf(404).equals(httpStatus);
    }

    private static String releaseStatusMessage(String errorCode, HttpStatusCode status) {
        if ("RELEASE_NOT_FOUND".equals(errorCode) || isNotFound(status)) {
            return BotMessageCatalog.RELEASE_NOT_FOUND;
        }
        if ("DEPLOYMENT_NOT_FOUND".equals(errorCode)) {
            return BotMessageCatalog.RELEASE_PIPELINE_NOT_FOUND;
        }
        if ("VALIDATION_ERROR".equals(errorCode)) {
            return BotMessageCatalog.RELEASE_STATUS_REFERENCE_REQUIRED;
        }
        return BotMessageCatalog.RELEASE_STATUS_FETCH_FAILED;
    }

    private static String releaseInitiationMessage(String errorCode, HttpStatusCode status) {
        if ("BUILD_MANIFEST_NOT_FOUND".equals(errorCode)) {
            return BotMessageCatalog.RELEASE_SOURCE_NOT_AVAILABLE;
        }
        if ("VALIDATION_ERROR".equals(errorCode) || isBadRequest(status)) {
            return BotMessageCatalog.RELEASE_ENVIRONMENT_REQUIRED;
        }
        if ("PIPELINE_CREATION_FAILED".equals(errorCode) || "INTEGRATION_SERVICE_ERROR".equals(errorCode)) {
            return BotMessageCatalog.RELEASE_START_FAILED;
        }
        return BotMessageCatalog.RELEASE_START_FAILED;
    }

    private static boolean hasViolation(
            Set<ConstraintViolation<AbstractIntentCommand>> violations,
            String propertyPath
    ) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .anyMatch(propertyPath::equals);
    }

    private static boolean isLinkRequired(String errorCode, HttpStatusCode status) {
        return LINK_REQUIRED_CODES.contains(errorCode)
                || status != null && (status.value() == 401 || status.value() == 403 || status.value() == 428);
    }

    private static boolean isNotFound(HttpStatusCode status) {
        return status != null && status.value() == 404;
    }

    private static boolean isBadRequest(HttpStatusCode status) {
        return status != null && status.value() == 400;
    }

    private static String normalizeCode(String code) {
        return StringUtils.hasText(code) ? code.toUpperCase(Locale.ROOT) : "";
    }

    private static String asString(Object value) {
        return value != null ? String.valueOf(value) : null;
    }
}
