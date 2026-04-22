package org.nextples.gitlabadapterservice.common.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApiPaths {

    public static final String API_BASE = "/api/v1/gitlab";
    public static final String RELEASES_INITIATE = API_BASE + "/releases/initiate";
    public static final String BUILD_MANIFESTS = API_BASE + "/build-manifests";
    public static final String PIPELINES = API_BASE + "/pipelines";
    public static final String PIPELINE_WEBHOOK = API_BASE + "/webhooks/pipeline";

    public static final String GITLAB_API_BASE = "/api/v4";

}
