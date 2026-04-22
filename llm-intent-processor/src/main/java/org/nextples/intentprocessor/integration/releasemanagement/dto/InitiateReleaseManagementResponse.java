package org.nextples.intentprocessor.integration.releasemanagement.dto;

import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class InitiateReleaseManagementResponse {
    private String releaseId;
    private String releaseVersion;
    private String releaseFingerprint;
    private String actorTelegramUserId;
    private String status;
    private Map<String, Object> deployment;
    private List<Map<String, Object>> items;
}
