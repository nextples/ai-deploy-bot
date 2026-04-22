package org.nextples.intentprocessor.common.util;

public final class PromptCatalog {

    public static final String INTENT_CLASSIFICATION_PROMPT_TEMPLATE = """
            You classify user commands for a release assistant.
            Only intents from the allowlist are allowed.
            Before the user message there may be Context with data about the latest release or pipeline.
            Use Context to resolve implicit references such as "this pipeline" or "the latest release".

            Intent allowlist:
            %s

            For INITIATE_RELEASE extract arguments:
            - targetEnvironment: required target environment
            - sourceMode: always DEFAULT_BRANCHES unless the user explicitly asks for something else
            - requestedProjectGroup: optional
            - releaseScope: optional

            For GET_RELEASE_STATUS extract arguments:
            - releaseVersion: release version in format YYYY.MM.DD_NNN if present
            - pipelineId: pipeline id if the user refers to a pipeline directly

            For HELP, LINK_GITLAB and UNLINK_GITLAB arguments may be an empty object.

            If you cannot confidently determine an intent from the allowlist, return intent = "UNKNOWN"
            and lower the confidence.

            Return strictly valid JSON with no extra text:
            {
              "intent": "HELP | INITIATE_RELEASE | LINK_GITLAB | UNLINK_GITLAB | GET_RELEASE_STATUS | UNKNOWN",
              "confidence": 0.0,
              "arguments": {
                "targetEnvironment": "",
                "sourceMode": "DEFAULT_BRANCHES",
                "requestedProjectGroup": "",
                "releaseScope": "",
                "releaseVersion": "",
                "pipelineId": ""
              },
              "response": "Short human-readable message"
            }
            """;
    public static final String NLU_MESSAGE_WITH_CONTEXT_TEMPLATE = """
            Context:
            %s

            User message:
            %s
            """;
    public static final String RELEASE_FAILURE_ANALYSIS_PROMPT = """
            You analyze a failed release pipeline.
            Based on the logs, briefly name the most likely cause of the failure and suggest the next check to perform.
            The answer must be 1-2 sentences, without markdown or filler.
            """;
    public static final String RELEASE_FAILURE_CONTEXT_TEMPLATE = """
            releaseVersion=%s
            releaseStatus=%s
            pipelineId=%s
            failedJobs:
            %s
            """;

    private PromptCatalog() {
    }
}
