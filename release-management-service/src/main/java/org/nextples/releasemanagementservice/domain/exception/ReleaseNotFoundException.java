package org.nextples.releasemanagementservice.domain.exception;

import org.nextples.releasemanagementservice.common.constants.ErrorCodes;

public class ReleaseNotFoundException extends DomainException {

    public ReleaseNotFoundException(String releaseId) {
        this("id", releaseId);
    }

    public static ReleaseNotFoundException byVersion(String releaseVersion) {
        return new ReleaseNotFoundException("releaseVersion", releaseVersion);
    }

    public static ReleaseNotFoundException byPipelineId(long pipelineId) {
        return new ReleaseNotFoundException("pipelineId", String.valueOf(pipelineId));
    }

    private ReleaseNotFoundException(String identifierType, String identifierValue) {
        super(
                ErrorCodes.RELEASE_NOT_FOUND,
                "Release not found",
                "Release with %s %s was not found".formatted(identifierType, identifierValue),
                404
        );
    }
}
