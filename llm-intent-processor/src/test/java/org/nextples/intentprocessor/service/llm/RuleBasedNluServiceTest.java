package org.nextples.intentprocessor.service.llm;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.nextples.intentprocessor.model.NluResult;

class RuleBasedNluServiceTest {

    private final RuleBasedNluService service = new RuleBasedNluService();

    @Test
    void shouldRecognizeStartCommandAsHelpRequest() {
        NluResult result = service.parse("/start", null);

        assertThat(result.getIntent()).isEqualTo("HELP");
        assertThat(result.getConfidence()).isGreaterThanOrEqualTo(0.9d);
    }

    @Test
    void shouldRecognizeReleaseRequestInRussian() {
        NluResult result = service.parse("Сделай релиз последней версии на тест", null);

        assertThat(result.getIntent()).isEqualTo("INITIATE_RELEASE");
        assertThat(result.getConfidence()).isGreaterThanOrEqualTo(0.9d);
        assertThat(result.getArguments())
                .containsEntry("targetEnvironment", "test")
                .containsEntry("sourceMode", "DEFAULT_BRANCHES");
    }

    @Test
    void shouldRecognizeGitlabLinkRequestInRussian() {
        NluResult result = service.parse("я хочу привязать gitlab аккаунт", null);

        assertThat(result.getIntent()).isEqualTo("LINK_GITLAB");
        assertThat(result.getConfidence()).isGreaterThanOrEqualTo(0.9d);
    }

    @Test
    void shouldRecognizeGitlabUnlinkRequestInRussian() {
        NluResult result = service.parse("отвяжи gitlab аккаунт", null);

        assertThat(result.getIntent()).isEqualTo("UNLINK_GITLAB");
        assertThat(result.getConfidence()).isGreaterThanOrEqualTo(0.9d);
    }

    @Test
    void shouldRecognizeReleaseStatusRequestByVersion() {
        NluResult result = service.parse("покажи статус релиза 2026.04.20_003", null);

        assertThat(result.getIntent()).isEqualTo("GET_RELEASE_STATUS");
        assertThat(result.getArguments()).containsEntry("releaseVersion", "2026.04.20_003");
    }

    @Test
    void shouldRecognizeContextualReleaseStatusRequestWithoutExplicitVersion() {
        NluResult result = service.parse(
                "покажи статус по этому пайплайну",
                "sourceChannel=telegram\nactiveReleaseVersion=2026.04.20_003\nactivePipelineId=2118"
        );

        assertThat(result.getIntent()).isEqualTo("GET_RELEASE_STATUS");
        assertThat(result.getArguments()).isEmpty();
    }

    @Test
    void shouldReturnFriendlyErrorForUnknownText() {
        NluResult result = service.parse("как погода сегодня", null);

        assertThat(result.getIntent()).isNull();
        assertThat(result.getResponse()).contains("Не понял запрос");
    }
}
