package org.nextples.intentprocessor.service.pipeline.commands.example;

import an.awesome.pipelinr.Command;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.service.pipeline.IntentDesc;
import lombok.Data;

/** Пример простого intent'а — без middleware, без entities. */
@IntentDesc(intent = "greet", description = "Пользователь здоровается")
@Data
public class GreetCommand implements Command<ProcessingResponse> {
}
