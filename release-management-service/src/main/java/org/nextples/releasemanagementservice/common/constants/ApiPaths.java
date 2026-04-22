package org.nextples.releasemanagementservice.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApiPaths {

    public static final String API_BASE = "/api/v1";
    public static final String RELEASES = API_BASE + "/releases";
    public static final String INTERNAL_DEPLOYMENTS = API_BASE + "/internal/deployments";
    public static final String INTERNAL_GITLAB_EVENTS = API_BASE + "/internal/gitlab-events";
}
