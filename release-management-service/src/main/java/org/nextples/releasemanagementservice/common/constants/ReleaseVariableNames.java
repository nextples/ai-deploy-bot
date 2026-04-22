package org.nextples.releasemanagementservice.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReleaseVariableNames {

    public static final String DEPLOY_ENVIRONMENT = "DEPLOY_ENVIRONMENT";
    public static final String RELEASE_ID = "RELEASE_ID";
    public static final String RELEASE_FINGERPRINT = "RELEASE_FINGERPRINT";
    public static final String BACKEND_IMAGE_REF = "BACKEND_IMAGE_REF";
    public static final String FRONTEND_IMAGE_REF = "FRONTEND_IMAGE_REF";
    public static final String NEURAL_IMAGE_REF = "NEURAL_IMAGE_REF";
}
