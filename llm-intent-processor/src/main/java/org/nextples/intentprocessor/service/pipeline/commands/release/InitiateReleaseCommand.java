package org.nextples.intentprocessor.service.pipeline.commands.release;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.nextples.intentprocessor.model.SourceMode;
import org.nextples.intentprocessor.service.pipeline.IntentDesc;
import org.nextples.intentprocessor.service.pipeline.commands.AbstractIntentCommand;

@Data
@EqualsAndHashCode(callSuper = true)
@IntentDesc(
        intent = "INITIATE_RELEASE",
        description = "Пользователь хочет инициировать релиз в указанное окружение",
        entitiesHint = """
                targetEnvironment: обязательное целевое окружение
                sourceMode: DEFAULT_BRANCHES
                requestedProjectGroup: опционально
                releaseScope: опционально
                """
)
public class InitiateReleaseCommand extends AbstractIntentCommand {

    @NotBlank
    private String targetEnvironment;

    @NotNull
    private SourceMode sourceMode;

    private String requestedProjectGroup;
    private String releaseScope;
}
