package org.nextples.intentprocessor.integration.gitlabauth.dto;

import java.util.UUID;
import lombok.Data;

@Data
public class CreateLinkGitlabAuthResponse {

    private UUID linkRequestId;
    private String telegramUserId;
    private String status;
    private String linkUrl;
}
