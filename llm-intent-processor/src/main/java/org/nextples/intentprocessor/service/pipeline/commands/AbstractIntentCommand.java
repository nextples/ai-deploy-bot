package org.nextples.intentprocessor.service.pipeline.commands;

import an.awesome.pipelinr.Command;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.model.SupportedIntent;

@Getter
@Setter
public abstract class AbstractIntentCommand implements Command<ProcessingResponse> {

    @NotNull
    private SupportedIntent intent;

    @NotBlank
    private String telegramUserId;

    @NotBlank
    private String chatId;

    private String messageId;

    @NotBlank
    private String originalText;

    @NotBlank
    private String correlationId;

    @NotNull
    private Instant timestamp;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private Double confidence;

    public String getCommandType() {
        return intent != null ? intent.name() : "UNKNOWN";
    }
}
