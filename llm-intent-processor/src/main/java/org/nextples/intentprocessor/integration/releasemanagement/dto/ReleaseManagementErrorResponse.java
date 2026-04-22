package org.nextples.intentprocessor.integration.releasemanagement.dto;

import lombok.Data;

@Data
public class ReleaseManagementErrorResponse {
    private String code;
    private String message;
    private String details;
}
