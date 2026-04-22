package org.nextples.releasemanagementservice.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IntegrationApiPaths {

    public static final String API_BASE = "/api/v1/gitlab";
    public static final String BUILD_MANIFESTS_LATEST_SUCCESSFUL = API_BASE + "/build-manifests/latest-successful";
    public static final String RELEASES_INITIATE = API_BASE + "/releases/initiate";
    public static final String PIPELINES = API_BASE + "/pipelines";
}
