package org.nextples.intentprocessor.service.pipeline.commands.gitlab;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.nextples.intentprocessor.service.pipeline.IntentDesc;
import org.nextples.intentprocessor.service.pipeline.commands.AbstractIntentCommand;

@Data
@EqualsAndHashCode(callSuper = true)
@IntentDesc(
        intent = "UNLINK_GITLAB",
        description = "\u041f\u043e\u043b\u044c\u0437\u043e\u0432\u0430\u0442\u0435\u043b\u044c \u0445\u043e\u0447\u0435\u0442 \u043e\u0442\u0432\u044f\u0437\u0430\u0442\u044c GitLab-\u0430\u043a\u043a\u0430\u0443\u043d\u0442"
)
public class UnlinkGitlabCommand extends AbstractIntentCommand {
}
