package org.nextples.gitlabadapterservice.common.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GitLabHeaderNames {

    public static final String PRIVATE_TOKEN = "PRIVATE-TOKEN";
    public static final String X_GITLAB_EVENT = "X-Gitlab-Event";
    public static final String X_GITLAB_TOKEN = "X-Gitlab-Token";
    public static final String X_CORRELATION_ID = "X-Correlation-Id";
    public static final String X_ACTOR_TELEGRAM_USER_ID = "X-Actor-Telegram-User-Id";
    public static final String X_AUTH_MODE = "X-Auth-Mode";

}
