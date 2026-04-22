package org.nextples.intentprocessor.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import an.awesome.pipelinr.Command;
import an.awesome.pipelinr.Notification;
import an.awesome.pipelinr.Pipeline;
import an.awesome.pipelinr.Pipelinr;
import jakarta.validation.Validation;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.config.IntentProcessorProperties;
import org.nextples.intentprocessor.context.model.ConversationContextSnapshot;
import org.nextples.intentprocessor.context.port.ConversationContextRepositoryPort;
import org.nextples.intentprocessor.context.service.ConversationContextService;
import org.nextples.intentprocessor.dto.LlmRequest;
import org.nextples.intentprocessor.dto.LlmResponse;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.dto.ProcessingStatus;
import org.nextples.intentprocessor.integration.gitlabauth.GitlabAuthServiceClient;
import org.nextples.intentprocessor.integration.gitlabauth.dto.GitlabAuthClientResult;
import org.nextples.intentprocessor.integration.releasemanagement.ReleaseManagementServiceClient;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientOutcome;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseManagementClientResult;
import org.nextples.intentprocessor.integration.releasemanagement.dto.ReleaseStatusClientResult;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.service.llm.LlmIntentProvider;
import org.nextples.intentprocessor.service.llm.LlmProvider;
import org.nextples.intentprocessor.service.llm.ReleaseFailureAnalysisService;
import org.nextples.intentprocessor.service.pipeline.CommandIntentProcessor;
import org.nextples.intentprocessor.service.pipeline.commands.example.GreetHandler;
import org.nextples.intentprocessor.service.pipeline.commands.example.HelpCommandFactory;
import org.nextples.intentprocessor.service.pipeline.commands.example.HelpEnrichmentMiddleware;
import org.nextples.intentprocessor.service.pipeline.commands.example.HelpHandler;
import org.nextples.intentprocessor.service.pipeline.commands.gitlab.LinkGitlabCommandFactory;
import org.nextples.intentprocessor.service.pipeline.commands.gitlab.LinkGitlabHandler;
import org.nextples.intentprocessor.service.pipeline.commands.gitlab.UnlinkGitlabCommandFactory;
import org.nextples.intentprocessor.service.pipeline.commands.gitlab.UnlinkGitlabHandler;
import org.nextples.intentprocessor.service.pipeline.commands.release.GetReleaseStatusCommandFactory;
import org.nextples.intentprocessor.service.pipeline.commands.release.GetReleaseStatusHandler;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseCommandFactory;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseHandler;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandFactory;
import org.nextples.intentprocessor.service.pipeline.dispatch.IntentCommandRegistry;
import org.nextples.intentprocessor.service.pipeline.middleware.ConfidenceMiddleware;
import org.nextples.intentprocessor.service.pipeline.middleware.CorrelationLoggingMiddleware;
import org.nextples.intentprocessor.service.pipeline.middleware.ValidationMiddleware;
import org.nextples.intentprocessor.support.TestDataFactory;

class ProcessingServiceIntegrationTest {

    private LlmIntentProvider llmIntentProvider;
    private ReleaseManagementServiceClient releaseManagementServiceClient;
    private GitlabAuthServiceClient gitlabAuthServiceClient;
    private ProcessingService processingService;

    @BeforeEach
    void setUp() {
        llmIntentProvider = mock(LlmIntentProvider.class);
        releaseManagementServiceClient = mock(ReleaseManagementServiceClient.class);
        gitlabAuthServiceClient = mock(GitlabAuthServiceClient.class);
        LlmProvider llmProvider = mock(LlmProvider.class);
        when(llmProvider.complete(any(LlmRequest.class)))
                .thenReturn(LlmResponse.builder().success(true).content("Короткая справка").build());
        when(llmProvider.isAvailable()).thenReturn(false);

        IntentProcessorProperties properties = new IntentProcessorProperties();
        Pipeline pipeline = new Pipelinr()
                .with(() -> Stream.of(
                        (Command.Handler) new HelpHandler(),
                        (Command.Handler) new InitiateReleaseHandler(releaseManagementServiceClient),
                        (Command.Handler) new GetReleaseStatusHandler(
                                releaseManagementServiceClient,
                                new ReleaseFailureAnalysisService(llmProvider)
                        ),
                        (Command.Handler) new LinkGitlabHandler(gitlabAuthServiceClient),
                        (Command.Handler) new UnlinkGitlabHandler(gitlabAuthServiceClient),
                        (Command.Handler) new GreetHandler()
                ))
                .with(() -> Stream.<Notification.Handler>empty())
                .with(() -> Stream.of(
                        new CorrelationLoggingMiddleware(),
                        new ConfidenceMiddleware(properties),
                        new ValidationMiddleware(Validation.buildDefaultValidatorFactory().getValidator()),
                        new HelpEnrichmentMiddleware(llmProvider)
                ));

        Map<String, IntentCommandFactory> factories = Map.of(
                "HELP", new HelpCommandFactory(),
                "INITIATE_RELEASE", new InitiateReleaseCommandFactory(),
                "GET_RELEASE_STATUS", new GetReleaseStatusCommandFactory(),
                "LINK_GITLAB", new LinkGitlabCommandFactory(),
                "UNLINK_GITLAB", new UnlinkGitlabCommandFactory()
        );

        ConversationContextRepositoryPort contextRepositoryPort = new ConversationContextRepositoryPort() {
            private final Map<String, ConversationContextSnapshot> storage = new ConcurrentHashMap<>();

            @Override
            public Optional<ConversationContextSnapshot> findByScopeKey(String scopeKey) {
                return Optional.ofNullable(storage.get(scopeKey));
            }

            @Override
            public ConversationContextSnapshot save(ConversationContextSnapshot snapshot) {
                storage.put(snapshot.getScopeKey(), snapshot);
                return snapshot;
            }
        };

        CommandIntentProcessor processor = new CommandIntentProcessor(pipeline, new IntentCommandRegistry(factories));
        processingService = new ProcessingService(
                llmIntentProvider,
                processor,
                new ConversationContextService(contextRepositoryPort, properties)
        );
    }

    @Test
    void shouldProcessSuccessfulInitiateReleaseFlow() {
        ProcessingRequest request = TestDataFactory.processingRequest();
        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("INITIATE_RELEASE")
                .confidence(0.95d)
                .arguments(Map.of("targetEnvironment", "prod", "sourceMode", "DEFAULT_BRANCHES"))
                .build());
        when(releaseManagementServiceClient.initiateRelease(any())).thenReturn(
                ReleaseManagementClientResult.builder()
                        .outcome(ReleaseManagementClientOutcome.SUCCESS)
                        .message("Релиз успешно инициирован.")
                        .payload(Map.of("releaseId", "rel-1", "status", "DEPLOY_REQUESTED", "releaseVersion", "2026.04.20_003"))
                        .build()
        );

        ProcessingResponse response = processingService.process(request);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.SUCCESS);
        assertThat(response.getCommandType()).isEqualTo("INITIATE_RELEASE");
        assertThat(response.getCorrelationId()).isEqualTo(request.getCorrelationId());
        assertThat(response.getMetadata()).containsEntry("releaseId", "rel-1");
    }

    @Test
    void shouldProcessReleaseStatusFlow() {
        ProcessingRequest request = TestDataFactory.processingRequest();
        request.setText("статус релиза 2026.04.20_003");
        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("GET_RELEASE_STATUS")
                .confidence(0.95d)
                .arguments(Map.of("releaseVersion", "2026.04.20_003"))
                .build());
        when(releaseManagementServiceClient.getReleaseStatus(any())).thenReturn(
                ReleaseStatusClientResult.builder()
                        .outcome(ReleaseManagementClientOutcome.SUCCESS)
                        .releaseStatus(TestDataFactory.failedReleaseStatusResponse())
                        .build()
        );

        ProcessingResponse response = processingService.process(request);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.SUCCESS);
        assertThat(response.getCommandType()).isEqualTo("GET_RELEASE_STATUS");
        assertThat(response.getMetadata()).containsEntry("releaseVersion", "2026.04.20_003");
        assertThat(response.getMessage()).contains("Pipeline 2118");
    }

    @Test
    void shouldResolveImplicitStatusReferenceFromStoredContext() {
        ProcessingRequest releaseRequest = TestDataFactory.processingRequest();
        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("INITIATE_RELEASE")
                .confidence(0.95d)
                .arguments(Map.of("targetEnvironment", "test", "sourceMode", "DEFAULT_BRANCHES"))
                .build());
        when(releaseManagementServiceClient.initiateRelease(any())).thenReturn(
                ReleaseManagementClientResult.builder()
                        .outcome(ReleaseManagementClientOutcome.SUCCESS)
                        .message("Релиз инициирован.")
                        .payload(Map.of(
                                "releaseId", "rel-1",
                                "releaseVersion", "2026.04.20_003",
                                "pipelineId", 2118,
                                "status", "DEPLOY_REQUESTED"
                        ))
                        .build()
        );

        processingService.process(releaseRequest);

        ProcessingRequest statusRequest = TestDataFactory.processingRequest();
        statusRequest.setMessageId("message-2");
        statusRequest.setText("покажи статус по этому пайплайну");

        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("GET_RELEASE_STATUS")
                .confidence(0.91d)
                .arguments(Map.of())
                .build());
        when(releaseManagementServiceClient.getReleaseStatus(any())).thenReturn(
                ReleaseStatusClientResult.builder()
                        .outcome(ReleaseManagementClientOutcome.SUCCESS)
                        .releaseStatus(TestDataFactory.failedReleaseStatusResponse())
                        .build()
        );

        ProcessingResponse response = processingService.process(statusRequest);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.SUCCESS);
        assertThat(response.getMetadata()).containsEntry("pipelineId", 2118L);
        assertThat(response.getMetadata()).containsEntry("releaseVersion", "2026.04.20_003");
    }

    @Test
    void shouldRejectLowConfidenceRequestBeforeHandler() {
        ProcessingRequest request = TestDataFactory.processingRequest();
        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("INITIATE_RELEASE")
                .confidence(0.2d)
                .arguments(Map.of("targetEnvironment", "prod"))
                .build());

        ProcessingResponse response = processingService.process(request);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.REJECTED);
        verifyNoInteractions(releaseManagementServiceClient);
    }

    @Test
    void shouldReturnNotRecognizedForUnsupportedIntent() {
        ProcessingRequest request = TestDataFactory.processingRequest();
        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("UNKNOWN")
                .confidence(0.15d)
                .response("Команда не поддерживается")
                .build());

        ProcessingResponse response = processingService.process(request);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.NOT_RECOGNIZED);
        assertThat(response.getMessage()).isEqualTo("Команда не поддерживается");
    }

    @Test
    void shouldReturnFailedWhenDownstreamReturnsFailure() {
        ProcessingRequest request = TestDataFactory.processingRequest();
        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("INITIATE_RELEASE")
                .confidence(0.95d)
                .arguments(Map.of("targetEnvironment", "prod"))
                .build());
        when(releaseManagementServiceClient.initiateRelease(any())).thenReturn(
                ReleaseManagementClientResult.builder()
                        .outcome(ReleaseManagementClientOutcome.FAILURE)
                        .message("Failed to create deploy pipeline")
                        .payload(Map.of("errorCode", "PIPELINE_CREATION_FAILED"))
                        .build()
        );

        ProcessingResponse response = processingService.process(request);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(response.getMetadata()).containsEntry("errorCode", "PIPELINE_CREATION_FAILED");
    }

    @Test
    void shouldReturnUserActionRequiredWhenReleaseDownstreamRequestsLinking() {
        ProcessingRequest request = TestDataFactory.processingRequest();
        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("INITIATE_RELEASE")
                .confidence(0.95d)
                .arguments(Map.of("targetEnvironment", "prod"))
                .build());
        when(releaseManagementServiceClient.initiateRelease(any())).thenReturn(
                ReleaseManagementClientResult.builder()
                        .outcome(ReleaseManagementClientOutcome.USER_ACTION_REQUIRED)
                        .message("Сначала привяжите GitLab-аккаунт.")
                        .payload(Map.of("errorCode", "GITLAB_ACCOUNT_LINK_REQUIRED"))
                        .build()
        );

        ProcessingResponse response = processingService.process(request);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.USER_ACTION_REQUIRED);
        assertThat(response.getMessage()).contains("GitLab");
    }

    @Test
    void shouldReturnUserActionRequiredWithUrlForLinkGitlabIntent() {
        ProcessingRequest request = TestDataFactory.processingRequest();
        request.setText("/link_gitlab");
        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("LINK_GITLAB")
                .confidence(0.97d)
                .arguments(Map.of())
                .build());
        when(gitlabAuthServiceClient.createLink(request.getTelegramUserId(), request.getCorrelationId())).thenReturn(
                GitlabAuthClientResult.builder()
                        .message("Откройте ссылку для привязки GitLab.")
                        .url("https://auth.example/api/v1/oauth/start?token=abc")
                        .metadata(Map.of("linkRequestId", "req-1"))
                        .build()
        );

        ProcessingResponse response = processingService.process(request);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.USER_ACTION_REQUIRED);
        assertThat(response.getCommandType()).isEqualTo("LINK_GITLAB");
        assertThat(response.getUrl()).isEqualTo("https://auth.example/api/v1/oauth/start?token=abc");
        assertThat(response.getMetadata()).containsEntry("linkRequestId", "req-1");
    }

    @Test
    void shouldProcessUnlinkGitlabIntent() {
        ProcessingRequest request = TestDataFactory.processingRequest();
        request.setText("/unlink_gitlab");
        when(llmIntentProvider.recognize(any(ProcessingRequest.class))).thenReturn(NluResult.builder()
                .intent("UNLINK_GITLAB")
                .confidence(0.97d)
                .arguments(Map.of())
                .build());
        when(gitlabAuthServiceClient.unlink(request.getTelegramUserId(), request.getCorrelationId())).thenReturn(
                GitlabAuthClientResult.builder()
                        .message("GitLab-аккаунт отвязан.")
                        .metadata(Map.of("linkStatus", "UNLINKED"))
                        .build()
        );

        ProcessingResponse response = processingService.process(request);

        assertThat(response.getStatus()).isEqualTo(ProcessingStatus.SUCCESS);
        assertThat(response.getCommandType()).isEqualTo("UNLINK_GITLAB");
        assertThat(response.getMessage()).isEqualTo("GitLab-аккаунт отвязан.");
        assertThat(response.getMetadata()).containsEntry("linkStatus", "UNLINKED");
    }
}
