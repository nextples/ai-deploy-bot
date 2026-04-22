package org.nextples.intentprocessor.service.pipeline.commands.example;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.nextples.intentprocessor.service.pipeline.IntentDesc;
import org.nextples.intentprocessor.service.pipeline.commands.AbstractIntentCommand;

@Data
@EqualsAndHashCode(callSuper = true)
@IntentDesc(
        intent = "HELP",
        description = "Пользователь просит подсказку по доступным командам и формату релизной команды"
)
public class HelpCommand extends AbstractIntentCommand {

    private String context;
    private String enrichedHelp;
}
