package org.nextples.intentprocessor.service.llm;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.Builder;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.common.util.LogMessageCatalog;
import org.nextples.intentprocessor.common.util.PromptCatalog;
import org.nextples.intentprocessor.dto.LlmRequest;
import org.nextples.intentprocessor.dto.LlmResponse;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusManagementResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
public class ReleaseFailureAnalysisService {

    private static final int MAX_TRACE_CHARS = 4_000;
    private static final int MAX_LINES_PER_JOB = 12;

    private final LlmProvider llmProvider;

    public ReleaseFailureAnalysisService(LlmProvider llmProvider) {
        this.llmProvider = llmProvider;
    }

    public FailureAnalysis analyze(ReleaseStatusManagementResponse status) {
        if (status == null || status.getFailedJobs() == null || status.getFailedJobs().isEmpty()) {
            return FailureAnalysis.unavailable();
        }

        String fallbackSummary = buildHeuristicSummary(status);
        if (!llmProvider.isAvailable()) {
            return FailureAnalysis.heuristic(fallbackSummary);
        }

        String message = buildFailureContext(status);
        try {
            LlmResponse response = llmProvider.complete(LlmRequest.builder()
                    .prompt(PromptCatalog.RELEASE_FAILURE_ANALYSIS_PROMPT)
                    .message(message)
                    .build());
            if (response.isSuccess() && StringUtils.hasText(response.getContent())) {
                return FailureAnalysis.llm(response.getContent().trim());
            }
        } catch (RuntimeException exception) {
            log.warn(LogMessageCatalog.RELEASE_FAILURE_ANALYSIS_FAILED, exception.getMessage());
        }

        return FailureAnalysis.heuristic(fallbackSummary);
    }

    private String buildFailureContext(ReleaseStatusManagementResponse status) {
        List<String> jobBlocks = new ArrayList<>();
        for (ReleaseStatusManagementResponse.FailedJobSummary job : status.getFailedJobs()) {
            StringBuilder builder = new StringBuilder();
            builder.append("job=").append(job.getJobName());
            if (StringUtils.hasText(job.getStage())) {
                builder.append(", stage=").append(job.getStage());
            }
            builder.append(System.lineSeparator());
            builder.append(extractRelevantTrace(job.getTrace(), job.getTraceErrorMessage()));
            jobBlocks.add(builder.toString());
        }

        return PromptCatalog.RELEASE_FAILURE_CONTEXT_TEMPLATE.formatted(
                status.getReleaseVersion(),
                status.getStatus(),
                status.getDeployment() != null ? status.getDeployment().getPipelineId() : null,
                String.join(System.lineSeparator() + System.lineSeparator(), jobBlocks)
        );
    }

    private String buildHeuristicSummary(ReleaseStatusManagementResponse status) {
        String combinedText = status.getFailedJobs().stream()
                .map(job -> (job.getTrace() == null ? "" : job.getTrace()) + "\n"
                        + (job.getTraceErrorMessage() == null ? "" : job.getTraceErrorMessage()))
                .collect(Collectors.joining("\n"))
                .toLowerCase(Locale.ROOT);

        if (combinedText.contains("manifest for") && combinedText.contains("not found")) {
            return BotMessageCatalog.FAILURE_ANALYSIS_MANIFEST_NOT_FOUND;
        }
        if (combinedText.contains("denied") || combinedText.contains("forbidden") || combinedText.contains("unauthorized")) {
            return BotMessageCatalog.FAILURE_ANALYSIS_ACCESS;
        }
        if (combinedText.contains("connection refused") || combinedText.contains("no such host") || combinedText.contains("i/o timeout")) {
            return BotMessageCatalog.FAILURE_ANALYSIS_NETWORK;
        }
        if (combinedText.contains("script returned exit code") || combinedText.contains("job failed")) {
            return BotMessageCatalog.FAILURE_ANALYSIS_DEPLOY_JOB;
        }

        String failedJobs = status.getFailedJobs().stream()
                .map(ReleaseStatusManagementResponse.FailedJobSummary::getJobName)
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(", "));
        if (StringUtils.hasText(failedJobs)) {
            return BotMessageCatalog.failureAnalysisFailedJobsMessage(failedJobs);
        }
        return BotMessageCatalog.FAILURE_ANALYSIS_FALLBACK;
    }

    private String extractRelevantTrace(String trace, String traceErrorMessage) {
        List<String> lines = new ArrayList<>();
        if (StringUtils.hasText(trace)) {
            String[] traceLines = trace.split("\\R");
            for (String line : traceLines) {
                String normalized = line.toLowerCase(Locale.ROOT);
                if (normalized.contains("error")
                        || normalized.contains("failed")
                        || normalized.contains("denied")
                        || normalized.contains("forbidden")
                        || normalized.contains("not found")
                        || normalized.contains("timeout")
                        || normalized.contains("refused")
                        || normalized.contains("unauthorized")) {
                    lines.add(line.trim());
                    if (lines.size() >= MAX_LINES_PER_JOB) {
                        break;
                    }
                }
            }
            if (lines.isEmpty()) {
                int start = Math.max(0, traceLines.length - MAX_LINES_PER_JOB);
                for (int index = start; index < traceLines.length; index++) {
                    lines.add(traceLines[index].trim());
                }
            }
        }
        if (lines.isEmpty() && StringUtils.hasText(traceErrorMessage)) {
            lines.add(traceErrorMessage.trim());
        }

        String joined = lines.stream()
                .filter(StringUtils::hasText)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(System.lineSeparator()));
        if (!StringUtils.hasText(joined)) {
            return BotMessageCatalog.TRACE_UNAVAILABLE;
        }
        return joined.length() <= MAX_TRACE_CHARS ? joined : joined.substring(0, MAX_TRACE_CHARS);
    }

    @Value
    @Builder
    public static class FailureAnalysis {
        String summary;
        String source;

        public static FailureAnalysis llm(String summary) {
            return FailureAnalysis.builder().summary(summary).source("llm").build();
        }

        public static FailureAnalysis heuristic(String summary) {
            return FailureAnalysis.builder().summary(summary).source("heuristic").build();
        }

        public static FailureAnalysis unavailable() {
            return FailureAnalysis.builder().summary("").source("none").build();
        }
    }
}
