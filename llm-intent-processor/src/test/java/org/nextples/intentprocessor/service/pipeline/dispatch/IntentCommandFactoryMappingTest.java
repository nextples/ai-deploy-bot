package org.nextples.intentprocessor.service.pipeline.dispatch;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.model.NluResult;
import org.nextples.intentprocessor.model.SourceMode;
import org.nextples.intentprocessor.model.SupportedIntent;
import org.nextples.intentprocessor.service.pipeline.commands.example.HelpCommand;
import org.nextples.intentprocessor.service.pipeline.commands.example.HelpCommandFactory;
import org.nextples.intentprocessor.service.pipeline.commands.gitlab.LinkGitlabCommand;
import org.nextples.intentprocessor.service.pipeline.commands.gitlab.LinkGitlabCommandFactory;
import org.nextples.intentprocessor.service.pipeline.commands.gitlab.UnlinkGitlabCommand;
import org.nextples.intentprocessor.service.pipeline.commands.gitlab.UnlinkGitlabCommandFactory;
import org.nextples.intentprocessor.service.pipeline.commands.release.GetReleaseStatusCommand;
import org.nextples.intentprocessor.service.pipeline.commands.release.GetReleaseStatusCommandFactory;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseCommand;
import org.nextples.intentprocessor.service.pipeline.commands.release.InitiateReleaseCommandFactory;

class IntentCommandFactoryMappingTest {

    @Test
    void shouldMapHelpIntentToHelpCommand() {
        HelpCommandFactory factory = new HelpCommandFactory();
        ProcessingRequest request = processingRequest();
        NluResult nlu = NluResult.builder()
                .intent("HELP")
                .confidence(0.94d)
                .arguments(Map.of())
                .build();

        HelpCommand command = factory.create(request, nlu);

        assertThat(command.getIntent()).isEqualTo(SupportedIntent.HELP);
        assertThat(command.getTelegramUserId()).isEqualTo(request.getTelegramUserId());
        assertThat(command.getChatId()).isEqualTo(request.getChatId());
        assertThat(command.getMessageId()).isEqualTo(request.getMessageId());
        assertThat(command.getCorrelationId()).isEqualTo(request.getCorrelationId());
        assertThat(command.getConfidence()).isEqualTo(0.94d);
        assertThat(command.getContext()).isEqualTo(request.getContext());
    }

    @Test
    void shouldMapLinkGitlabIntentToTypedCommand() {
        LinkGitlabCommandFactory factory = new LinkGitlabCommandFactory();
        ProcessingRequest request = processingRequest();
        NluResult nlu = NluResult.builder()
                .intent("LINK_GITLAB")
                .confidence(0.89d)
                .arguments(Map.of())
                .build();

        LinkGitlabCommand command = factory.create(request, nlu);

        assertThat(command.getIntent()).isEqualTo(SupportedIntent.LINK_GITLAB);
        assertThat(command.getTelegramUserId()).isEqualTo(request.getTelegramUserId());
        assertThat(command.getChatId()).isEqualTo(request.getChatId());
        assertThat(command.getMessageId()).isEqualTo(request.getMessageId());
        assertThat(command.getCorrelationId()).isEqualTo(request.getCorrelationId());
        assertThat(command.getConfidence()).isEqualTo(0.89d);
    }

    @Test
    void shouldMapUnlinkGitlabIntentToTypedCommand() {
        UnlinkGitlabCommandFactory factory = new UnlinkGitlabCommandFactory();
        ProcessingRequest request = processingRequest();
        NluResult nlu = NluResult.builder()
                .intent("UNLINK_GITLAB")
                .confidence(0.92d)
                .arguments(Map.of())
                .build();

        UnlinkGitlabCommand command = factory.create(request, nlu);

        assertThat(command.getIntent()).isEqualTo(SupportedIntent.UNLINK_GITLAB);
        assertThat(command.getTelegramUserId()).isEqualTo(request.getTelegramUserId());
        assertThat(command.getChatId()).isEqualTo(request.getChatId());
        assertThat(command.getMessageId()).isEqualTo(request.getMessageId());
        assertThat(command.getCorrelationId()).isEqualTo(request.getCorrelationId());
        assertThat(command.getConfidence()).isEqualTo(0.92d);
    }

    @Test
    void shouldMapInitiateReleaseIntentToTypedCommand() {
        InitiateReleaseCommandFactory factory = new InitiateReleaseCommandFactory();
        ProcessingRequest request = processingRequest();
        NluResult nlu = NluResult.builder()
                .intent("INITIATE_RELEASE")
                .confidence(0.91d)
                .arguments(Map.of(
                        "targetEnvironment", "stage",
                        "requestedProjectGroup", "payments",
                        "releaseScope", "backend-only"
                ))
                .build();

        InitiateReleaseCommand command = factory.create(request, nlu);

        assertThat(command.getIntent()).isEqualTo(SupportedIntent.INITIATE_RELEASE);
        assertThat(command.getTargetEnvironment()).isEqualTo("stage");
        assertThat(command.getSourceMode()).isEqualTo(SourceMode.DEFAULT_BRANCHES);
        assertThat(command.getRequestedProjectGroup()).isEqualTo("payments");
        assertThat(command.getReleaseScope()).isEqualTo("backend-only");
        assertThat(command.getOriginalText()).isEqualTo(request.getText());
        assertThat(command.getCorrelationId()).isEqualTo(request.getCorrelationId());
    }

    @Test
    void shouldMapReleaseStatusIntentToTypedCommand() {
        GetReleaseStatusCommandFactory factory = new GetReleaseStatusCommandFactory();
        ProcessingRequest request = processingRequest();
        NluResult nlu = NluResult.builder()
                .intent("GET_RELEASE_STATUS")
                .confidence(0.93d)
                .arguments(Map.of("releaseVersion", "2026.04.20_003"))
                .build();

        GetReleaseStatusCommand command = factory.create(request, nlu);

        assertThat(command.getIntent()).isEqualTo(SupportedIntent.GET_RELEASE_STATUS);
        assertThat(command.getReleaseVersion()).isEqualTo("2026.04.20_003");
        assertThat(command.getCorrelationId()).isEqualTo(request.getCorrelationId());
    }

    private ProcessingRequest processingRequest() {
        ProcessingRequest request = new ProcessingRequest();
        request.setTelegramUserId("123");
        request.setChatId("456");
        request.setMessageId("789");
        request.setText("init release stage");
        request.setCorrelationId("corr-1");
        request.setTimestamp(Instant.parse("2026-04-15T10:15:30Z"));
        request.setContext("telegram");
        return request;
    }
}
