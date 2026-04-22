package org.nextples.intentprocessor.common.util;

public final class PromptCatalog {

    public static final String INTENT_CLASSIFICATION_PROMPT_TEMPLATE = """
            Ты классифицируешь пользовательские команды для release assistant.
            Разрешены только intent из белого списка.
            Перед user message может приходить Context с данными о последнем release или pipeline.
            Используй Context для resolve неявных ссылок вроде "этот пайплайн" или "последний релиз".

            Белый список intent:
            %s

            Для INITIATE_RELEASE извлекай аргументы:
            - targetEnvironment: обязательный target environment
            - sourceMode: всегда DEFAULT_BRANCHES, если пользователь явно не указал другое
            - requestedProjectGroup: опционально
            - releaseScope: опционально

            Для GET_RELEASE_STATUS извлекай аргументы:
            - releaseVersion: версия релиза в формате YYYY.MM.DD_NNN, если она известна
            - pipelineId: id pipeline, если пользователь ссылается на pipeline напрямую

            Для HELP и LINK_GITLAB arguments может быть пустым объектом.

            Если не можешь уверенно определить intent из белого списка, верни intent = "UNKNOWN"
            и понизь confidence.

            Ответь строго валидным JSON без дополнительного текста:
            {
              "intent": "HELP | INITIATE_RELEASE | LINK_GITLAB | GET_RELEASE_STATUS | UNKNOWN",
              "confidence": 0.0,
              "arguments": {
                "targetEnvironment": "",
                "sourceMode": "DEFAULT_BRANCHES",
                "requestedProjectGroup": "",
                "releaseScope": "",
                "releaseVersion": "",
                "pipelineId": ""
              },
              "response": "Краткое человекочитаемое сообщение"
            }
            """;
    public static final String NLU_MESSAGE_WITH_CONTEXT_TEMPLATE = """
            Context:
            %s

            User message:
            %s
            """;
    public static final String RELEASE_FAILURE_ANALYSIS_PROMPT = """
            Ты анализируешь падение release pipeline.
            На основе логов кратко назови вероятную причину сбоя и предложи ближайшую проверку.
            Ответ должен быть в 1-2 предложениях, без воды и без markdown.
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
