package org.nextples.intentprocessor.common.util;

public final class BotMessageCatalog {

    public static final String LOW_CONFIDENCE_MESSAGE =
            "Не удалось уверенно распознать команду. Уточните запрос или используйте /start или /help.";
    public static final String REQUEST_NOT_RECOGNIZED = "Не удалось распознать запрос.";
    public static final String COMMAND_NOT_SUPPORTED = "Команда не поддерживается.";
    public static final String VALIDATION_FAILED_PREFIX = "Команда распознана, но не прошла валидацию: ";
    public static final String RELEASE_STATUS_REFERENCE_REQUIRED = "releaseVersion or pipelineId is required";
    public static final String GREETING_MESSAGE = "Привет! Чем могу помочь?";
    public static final String GITLAB_LINK_MESSAGE = "Откройте ссылку для привязки GitLab.";
    public static final String RELEASE_MANAGEMENT_CALL_FAILED =
            "Не удалось вызвать release-management-service.";
    public static final String RELEASE_STATUS_FETCH_FAILED =
            "Не удалось получить статус релиза из release-management-service.";
    public static final String GITLAB_AUTH_CALL_FAILED =
            "Не удалось вызвать gitlab-auth-service.";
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
            "Похоже, infra pipeline пытается скачать образ или digest, которого нет в registry. "
                    + "Проверьте publish job и соответствие image digest в build-manifest.";
    public static final String FAILURE_ANALYSIS_ACCESS =
            "Похоже на проблему с доступом к registry, GitLab API или секретам. "
                    + "Проверьте credentials и permissions в deploy pipeline.";
    public static final String FAILURE_ANALYSIS_NETWORK =
            "Похоже на сетевую проблему при доступе к registry или внешнему сервису. "
                    + "Проверьте доступность endpoint и network connectivity runner-а.";
    public static final String FAILURE_ANALYSIS_DEPLOY_JOB =
            "Pipeline упал внутри deploy job. Нужна проверка команд деплоя и переменных окружения в упавшей job.";
    public static final String FAILURE_ANALYSIS_FAILED_JOBS_TEMPLATE =
            "Pipeline завершился ошибкой в job: %s. Проверьте trace этой job и deploy-конфигурацию.";
    public static final String FAILURE_ANALYSIS_FALLBACK =
            "Pipeline завершился ошибкой, но явная причина из trace не определилась. Нужна ручная проверка failure logs.";
    public static final String HELP_MESSAGE = """
            Я помогаю запускать релизы и смотреть их статус.

            Что можно сделать:
            /start или /help
            Краткая справка по возможностям

            /link_gitlab
            Привязать GitLab-аккаунт, если бот попросит это сделать

            Примеры запросов:
            Выкати последнюю версию на тест
            Покажи статус релиза 2026.04.20_003
            Покажи статус по этому пайплайну

            Как начать:
            1. При необходимости выполните /link_gitlab
            2. Напишите, куда хотите выкатить релиз
            3. Если нужно, попросите показать статус релиза или пайплайна
            """;

    private static final String RELEASE_INITIATED_WITH_VERSION_AND_PIPELINE_TEMPLATE =
            "Релиз %s инициирован, pipeline %s создан.";
    private static final String RELEASE_INITIATED_WITH_VERSION_TEMPLATE =
            "Релиз %s успешно инициирован.";
    private static final String RELEASE_INITIATED_WITH_PIPELINE_TEMPLATE =
            "Релиз инициирован, pipeline %s создан.";
    private static final String RELEASE_INITIATED_TEMPLATE = "Релиз успешно инициирован.";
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
