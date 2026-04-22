package org.nextples.intentprocessor.integration.gitlabauth.dto;

import lombok.Data;

@Data
public class GitlabAuthErrorResponse {

    private String code;
    private String message;
    private Object details;
}
