package org.nextples.intentprocessor.service.pipeline.commands.release;

import jakarta.validation.constraints.AssertTrue;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.nextples.intentprocessor.common.util.BotMessageCatalog;
import org.nextples.intentprocessor.service.pipeline.IntentDesc;
import org.nextples.intentprocessor.service.pipeline.commands.AbstractIntentCommand;

@Data
@EqualsAndHashCode(callSuper = true)
@IntentDesc(
        intent = "GET_RELEASE_STATUS",
        description = "Пользователь хочет узнать статус релиза по releaseVersion или pipelineId",
        entitiesHint = """
                releaseVersion: версия релиза в формате YYYY.MM.DD_NNN, если она известна
                pipelineId: id pipeline, если пользователь ссылается на pipeline
                """
)
public class GetReleaseStatusCommand extends AbstractIntentCommand {

    private String releaseVersion;

    private Long pipelineId;

    @AssertTrue(message = BotMessageCatalog.RELEASE_STATUS_REFERENCE_REQUIRED)
    public boolean hasTargetReference() {
        return (releaseVersion != null && !releaseVersion.isBlank()) || pipelineId != null;
    }
}
