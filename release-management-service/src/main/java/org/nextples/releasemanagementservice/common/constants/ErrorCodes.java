package org.nextples.releasemanagementservice.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorCodes {

    public static final String BUILD_MANIFEST_NOT_FOUND = "BUILD_MANIFEST_NOT_FOUND";
    public static final String PIPELINE_CREATION_FAILED = "PIPELINE_CREATION_FAILED";
    public static final String RELEASE_NOT_FOUND = "RELEASE_NOT_FOUND";
    public static final String DEPLOYMENT_NOT_FOUND = "DEPLOYMENT_NOT_FOUND";
    public static final String INTEGRATION_SERVICE_ERROR = "INTEGRATION_SERVICE_ERROR";
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
}
