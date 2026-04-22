package org.nextples.intentprocessor.service.pipeline.dispatch;

import an.awesome.pipelinr.Command;
import org.nextples.intentprocessor.dto.ProcessingRequest;
import org.nextples.intentprocessor.dto.ProcessingResponse;
import org.nextples.intentprocessor.model.NluResult;

public interface IntentCommandFactory {
    Command<ProcessingResponse> create(ProcessingRequest request, NluResult nlu);
}
