package org.nextples.releasemanagementservice.domain.exception;

import org.nextples.releasemanagementservice.common.constants.ErrorCodes;

public class BuildManifestNotFoundException extends DomainException {

    public BuildManifestNotFoundException(String details) {
        super(
                ErrorCodes.BUILD_MANIFEST_NOT_FOUND,
                "Failed to build release from current master state",
                details,
                400
        );
    }
}
