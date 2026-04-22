package org.nextples.releasemanagementservice.api.dto.response;

import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FailureLogsResponse {

    UUID releaseId;
    List<FailedJobLogResponse> jobs;
}
