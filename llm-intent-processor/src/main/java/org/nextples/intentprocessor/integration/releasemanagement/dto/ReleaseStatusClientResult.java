package org.nextples.intentprocessor.integration.releasemanagement.dto;

import java.util.Collections;
import java.util.Map;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ReleaseStatusClientResult {

    ReleaseManagementClientOutcome outcome;
    String message;
    String errorCode;
    Integer httpStatus;
    ReleaseStatusManagementResponse releaseStatus;
    @Builder.Default
    Map<String, Object> payload = Collections.emptyMap();
}
