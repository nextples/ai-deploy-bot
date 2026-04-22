package org.nextples.intentprocessor.common.util;

public final class BotMessageCatalog {

    public static final String LOW_CONFIDENCE_MESSAGE =
            "Не уверен, что правильно понял запрос. Попробуйте уточнить команду или используйте /start.";
    public static final String REQUEST_NOT_RECOGNIZED =
            "Не понял запрос. Попробуйте написать, например: \"Выкати последнюю версию на тест\" или "
                    + "\"Покажи статус релиза 2026.04.20_003\".";
    public static final String COMMAND_NOT_SUPPORTED =
            "Пока не умею выполнять такой запрос. Используйте /start или /help, чтобы посмотреть доступные команды.";
    public static final String GENERIC_VALIDATION_FAILED =
            "Не хватает данных для выполнения команды. Уточните запрос или используйте /help.";
    public static final String RELEASE_ENVIRONMENT_REQUIRED =
            "Не понял, в какое окружение нужно выкатить релиз. Напишите, например: "
                    + "\"Выкати последнюю версию на тест\".";
    public static final String RELEASE_STATUS_REFERENCE_REQUIRED =
            "Не вижу, для какого релиза показать статус. Укажите номер релиза или pipeline, например: "
                    + "\"Покажи статус релиза 2026.04.20_003\".";
    public static final String GREETING_MESSAGE = "Привет! Чем могу помочь?";
    public static final String GITLAB_LINK_MESSAGE = "Откройте ссылку для привязки GitLab.";
    public static final String GITLAB_LINK_REQUIRED =
            "Перед этим нужно привязать GitLab. Используйте /link_gitlab, затем повторите команду.";
    public static final String GITLAB_LINK_PREPARATION_FAILED =
            "Сейчас не получается подготовить привязку GitLab. Попробуйте чуть позже.";
    public static final String GITLAB_LINK_RETRY =
            "Не удалось подготовить ссылку для привязки GitLab. Попробуйте еще раз через /link_gitlab.";
    public static final String GITLAB_LINK_EXPIRED =
            "Ссылка для привязки GitLab устарела. Запросите новую через /link_gitlab.";
    public static final String RELEASE_START_FAILED =
            "Не удалось запустить релиз. Попробуйте чуть позже.";
    public static final String RELEASE_STATUS_FETCH_FAILED =
            "Не удалось получить статус релиза. Попробуйте чуть позже.";
    public static final String RELEASE_SOURCE_NOT_AVAILABLE =
            "Не удалось подготовить релиз: не нашлась подходящая версия для выкладки.";
    public static final String RELEASE_NOT_FOUND =
            "Не нашел такой релиз. Проверьте номер релиза или укажите pipeline.";
    public static final String RELEASE_PIPELINE_NOT_FOUND =
            "Не удалось найти pipeline для этого релиза.";
    public static final String RELEASE_STATUS_UNKNOWN = "статус неизвестен";
    public static final String RELEASE_STATUS_REQUESTED = "деплой запрошен";
    public static final String RELEASE_STATUS_IN_PROGRESS = "деплой выполняется";
    public static final String RELEASE_STATUS_SUCCEEDED = "деплой успешно завершен";
    public static final String RELEASE_STATUS_FAILED = "деплой завершился с ошибкой";
    public static final String RELEASE_STATUS_PIPELINE_CREATED = "пайплайн создан и ожидает выполнения";
    public static final String FAILED_JOBS_TEMPLATE = " Упавшие job: %s.";
    public static final String PROBABLE_CAUSE_TEMPLATE = " Возможная причина: %s";
    public static final String CURRENT_STATUS_TEMPLATE = "текущий статус %s";
    public static final String TRACE_UNAVAILABLE = "trace unavailable";
    public static final String FAILURE_ANALYSIS_MANIFEST_NOT_FOUND =
            "Похоже, не удалось найти нужный образ для выкладки. Проверьте, что последняя версия была успешно собрана.";
    public static final String FAILURE_ANALYSIS_ACCESS =
            "Похоже на проблему с доступами. Проверьте, что у пайплайна есть нужные права и секреты.";
    public static final String FAILURE_ANALYSIS_NETWORK =
            "Похоже на временную сетевую проблему. Проверьте доступность нужных сервисов и повторите попытку.";
    public static final String FAILURE_ANALYSIS_DEPLOY_JOB =
            "Похоже, ошибка произошла во время шага выкладки. Проверьте команды деплоя и переменные окружения.";
    public static final String FAILURE_ANALYSIS_FAILED_JOBS_TEMPLATE =
            "Пайплайн завершился ошибкой в job: %s. Проверьте логи этой job.";
    public static final String FAILURE_ANALYSIS_FALLBACK =
            "Пайплайн завершился ошибкой, но точную причину по логам определить не удалось. Нужна дополнительная проверка.";
    public static final String HELP_MESSAGE = """
            Привет! Я помогаю запускать релизы и смотреть их статус.

            Что можно сделать:
            /start или /help
            Краткая справка по возможностям

            Примеры запросов:
            Выкати последнюю версию на тест
            Покажи статус релиза 2026.04.20_003
            Покажи статус по этому пайплайну

            Как начать:
            1. Привяжите GitLab-аккаунт
            2. Напишите, куда хотите выкатить релиз
            3. Если нужно, попросите показать статус релиза или пайплайна
            """;

    private static final String RELEASE_INITIATED_WITH_VERSION_AND_PIPELINE_TEMPLATE =
            "Релиз %s запущен. Pipeline %s создан.";
    private static final String RELEASE_INITIATED_WITH_VERSION_TEMPLATE =
            "Релиз %s успешно запущен.";
    private static final String RELEASE_INITIATED_WITH_PIPELINE_TEMPLATE =
            "Релиз запущен. Pipeline %s создан.";
    private static final String RELEASE_INITIATED_TEMPLATE = "Релиз успешно запущен.";
    private static final String RELEASE_STATUS_TEMPLATE = "Релиз %s: %s.";
    private static final String PIPELINE_TEMPLATE = " Pipeline %s.";

    private BotMessageCatalog() {
    }

    public static String releaseInitiatedMessage(String releaseVersion, Object pipelineId) {
        if (releaseVersion != null && pipelineId != null) {
            return RELEASE_INITIATED_WITH_VERSION_AND_PIPELINE_TEMPLATE.formatted(releaseVersion, pipelineId);
        }
        if (releaseVersion != null) {
            return RELEASE_INITIATED_WITH_VERSION_TEMPLATE.formatted(releaseVersion);
        }
        if (pipelineId != null) {
            return RELEASE_INITIATED_WITH_PIPELINE_TEMPLATE.formatted(pipelineId);
        }
        return RELEASE_INITIATED_TEMPLATE;
    }

    public static String releaseStatusMessage(String releaseVersion, String humanizedStatus) {
        return RELEASE_STATUS_TEMPLATE.formatted(releaseVersion, humanizedStatus);
    }

    public static String pipelineMessage(Object pipelineId) {
        return PIPELINE_TEMPLATE.formatted(pipelineId);
    }

    public static String failedJobsMessage(String failedJobs) {
        return FAILED_JOBS_TEMPLATE.formatted(failedJobs);
    }

    public static String probableCauseMessage(String summary) {
        return PROBABLE_CAUSE_TEMPLATE.formatted(summary);
    }

    public static String currentStatusMessage(String effectiveStatus) {
        return CURRENT_STATUS_TEMPLATE.formatted(effectiveStatus);
    }

    public static String failureAnalysisFailedJobsMessage(String failedJobs) {
        return FAILURE_ANALYSIS_FAILED_JOBS_TEMPLATE.formatted(failedJobs);
    }
}
