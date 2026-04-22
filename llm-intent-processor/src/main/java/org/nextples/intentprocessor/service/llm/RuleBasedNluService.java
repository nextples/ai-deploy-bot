package org.nextples.intentprocessor.service.llm;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.model.SourceMode;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RuleBasedNluService implements NluService {

    private static final Pattern NON_TEXT_PATTERN = Pattern.compile("[^\\p{L}\\p{N}_./\\- ]");
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern RELEASE_VERSION_PATTERN = Pattern.compile("\\b\\d{4}\\.\\d{2}\\.\\d{2}_\\d{3,}\\b");
    private static final Pattern PIPELINE_ID_PATTERN = Pattern.compile("\\b\\d{3,}\\b");

    private static final List<String> HELP_MARKERS = List.of(
            "/start",
            "/help",
            "start",
            "help",
            "помощь",
            "что умеешь",
            "что ты умеешь"
    );

    private static final List<String> LINK_MARKERS = List.of(
            "/link_gitlab",
            "link gitlab",
            "link_gitlab",
            "привяж",
            "привяз",
            "подключ",
            "свяж"
    );

    private static final List<String> UNLINK_MARKERS = List.of(
            "/unlink_gitlab",
            "unlink gitlab",
            "unlink_gitlab",
            "disconnect gitlab",
            "remove gitlab link",
            "отвяж",
            "отвяз",
            "удали привяз",
            "убери привяз"
    );

    private static final List<String> RELEASE_MARKERS = List.of(
            "/release",
            "release",
            "релиз",
            "деплой",
            "deploy",
            "выкат",
            "вылож"
    );

    private static final List<String> STATUS_MARKERS = List.of(
            "/release_status",
            "status",
            "pipeline status",
            "release status",
            "статус",
            "состояние",
            "лог",
            "логи",
            "ошибка",
            "ошибки",
            "что с релизом",
            "проверь релиз"
    );

    private static final Map<String, String> ENVIRONMENT_ALIASES = Map.ofEntries(
            Map.entry("dev", "dev"),
            Map.entry("develop", "dev"),
            Map.entry("development", "dev"),
            Map.entry("дев", "dev"),
            Map.entry("дева", "dev"),
            Map.entry("разработка", "dev"),
            Map.entry("test", "test"),
            Map.entry("testing", "test"),
            Map.entry("qa", "test"),
            Map.entry("тест", "test"),
            Map.entry("stage", "stage"),
            Map.entry("staging", "stage"),
            Map.entry("стейдж", "stage"),
            Map.entry("preprod", "preprod"),
            Map.entry("pre-prod", "preprod"),
            Map.entry("предпрод", "preprod"),
            Map.entry("prod", "prod"),
            Map.entry("production", "prod"),
            Map.entry("прод", "prod"),
            Map.entry("боевое", "prod"),
            Map.entry("бой", "prod")
    );

    @Override
    public NluResult parse(String text, String context) {
        String normalizedText = normalize(text);
        if (!StringUtils.hasText(normalizedText)) {
            return NluResult.error(text);
        }

        if (isHelpRequest(normalizedText)) {
            return recognized(text, SupportedIntent.HELP, 0.99d, Map.of());
        }

        if (isGitlabUnlinkRequest(normalizedText)) {
            return recognized(text, SupportedIntent.UNLINK_GITLAB, 0.98d, Map.of());
        }

        if (isGitlabLinkRequest(normalizedText)) {
            return recognized(text, SupportedIntent.LINK_GITLAB, 0.98d, Map.of());
        }

        String releaseVersion = resolveReleaseVersion(normalizedText);
        if (releaseVersion != null && isReleaseStatusRequest(normalizedText)) {
            return recognized(text, SupportedIntent.GET_RELEASE_STATUS, 0.97d, Map.of("releaseVersion", releaseVersion));
        }

        String pipelineId = resolvePipelineId(normalizedText, releaseVersion);
        if (pipelineId != null && isReleaseStatusRequest(normalizedText)) {
            return recognized(text, SupportedIntent.GET_RELEASE_STATUS, 0.94d, Map.of("pipelineId", pipelineId));
        }

        if (isReleaseStatusRequest(normalizedText) && hasConversationReference(context)) {
            return recognized(text, SupportedIntent.GET_RELEASE_STATUS, 0.88d, Map.of());
        }

        if (isReleaseRequest(normalizedText)) {
            Map<String, String> arguments = new LinkedHashMap<>();
            arguments.put("sourceMode", SourceMode.DEFAULT_BRANCHES.name());

            String environment = resolveEnvironment(normalizedText);
            if (StringUtils.hasText(environment)) {
                arguments.put("targetEnvironment", environment);
            }

            double confidence = StringUtils.hasText(environment) ? 0.97d : 0.80d;
            return recognized(text, SupportedIntent.INITIATE_RELEASE, confidence, arguments);
        }

        return NluResult.error(text);
    }

    private boolean isHelpRequest(String normalizedText) {
        return HELP_MARKERS.stream().anyMatch(normalizedText::contains);
    }

    private boolean isGitlabLinkRequest(String normalizedText) {
        if (normalizedText.contains("/link_gitlab") || normalizedText.contains("link gitlab")) {
            return true;
        }

        boolean mentionsGitlab = mentionsGitlab(normalizedText);
        boolean mentionsLinkAction = LINK_MARKERS.stream().anyMatch(normalizedText::contains);
        return mentionsGitlab && mentionsLinkAction;
    }

    private boolean isGitlabUnlinkRequest(String normalizedText) {
        if (normalizedText.contains("/unlink_gitlab") || normalizedText.contains("unlink gitlab")) {
            return true;
        }

        boolean mentionsGitlab = mentionsGitlab(normalizedText);
        boolean mentionsUnlinkAction = UNLINK_MARKERS.stream().anyMatch(normalizedText::contains);
        return mentionsGitlab && mentionsUnlinkAction;
    }

    private boolean mentionsGitlab(String normalizedText) {
        return normalizedText.contains("gitlab") || normalizedText.contains("гитлаб");
    }

    private boolean isReleaseRequest(String normalizedText) {
        return RELEASE_MARKERS.stream().anyMatch(normalizedText::contains);
    }

    private boolean isReleaseStatusRequest(String normalizedText) {
        return STATUS_MARKERS.stream().anyMatch(normalizedText::contains);
    }

    private String resolveEnvironment(String normalizedText) {
        for (String token : normalizedText.split(" ")) {
            String canonicalEnvironment = ENVIRONMENT_ALIASES.get(token);
            if (canonicalEnvironment != null) {
                return canonicalEnvironment;
            }
        }
        return null;
    }

    private String resolveReleaseVersion(String normalizedText) {
        var matcher = RELEASE_VERSION_PATTERN.matcher(normalizedText);
        return matcher.find() ? matcher.group() : null;
    }

    private String resolvePipelineId(String normalizedText, String releaseVersion) {
        if (releaseVersion != null) {
            return null;
        }
        var matcher = PIPELINE_ID_PATTERN.matcher(normalizedText);
        return matcher.find() ? matcher.group() : null;
    }

    private boolean hasConversationReference(String context) {
        if (!StringUtils.hasText(context)) {
            return false;
        }
        return context.contains("activeReleaseVersion=")
                || context.contains("activePipelineId=")
                || context.contains("lastReleaseVersion=")
                || context.contains("lastPipelineId=");
    }

    private NluResult recognized(
            String originalText,
            SupportedIntent intent,
            double confidence,
            Map<String, String> arguments
    ) {
        return NluResult.builder()
                .text(originalText)
                .intent(intent.name())
                .confidence(confidence)
                .arguments(arguments)
                .build();
    }

    private String normalize(String text) {
        if (!StringUtils.hasText(text)) {
            return "";
        }

        String normalized = text.toLowerCase(Locale.ROOT)
                .replace('ё', 'е');
        normalized = NON_TEXT_PATTERN.matcher(normalized).replaceAll(" ");
        normalized = WHITESPACE_PATTERN.matcher(normalized).replaceAll(" ").trim();
        return normalized;
    }
}
