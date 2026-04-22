package org.nextples.intentprocessor.service.pipeline.commands.gitlab;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.nextples.intentprocessor.service.pipeline.IntentDesc;
import org.nextples.intentprocessor.service.pipeline.commands.AbstractIntentCommand;

@Data
@EqualsAndHashCode(callSuper = true)
@IntentDesc(
        intent = "LINK_GITLAB",
        description = "Пользователь хочет привязать GitLab-аккаунт или получить ссылку на привязку"
)
public class LinkGitlabCommand extends AbstractIntentCommand {
}
