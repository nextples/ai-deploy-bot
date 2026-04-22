package org.nextples.releasemanagementservice.domain.exception;

import org.nextples.releasemanagementservice.common.constants.ErrorCodes;

public class PipelineCreationFailedException extends DomainException {

    public PipelineCreationFailedException(String details) {
        super(
                ErrorCodes.PIPELINE_CREATION_FAILED,
                "Failed to create deploy pipeline",
                details,
                502
        );
    }
}
