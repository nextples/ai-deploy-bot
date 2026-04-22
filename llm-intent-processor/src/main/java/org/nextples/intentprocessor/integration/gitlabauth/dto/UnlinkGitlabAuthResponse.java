package org.nextples.intentprocessor.integration.gitlabauth.dto;

import lombok.Data;

@Data
public class UnlinkGitlabAuthResponse {

    private String telegramUserId;
    private String status;
}
