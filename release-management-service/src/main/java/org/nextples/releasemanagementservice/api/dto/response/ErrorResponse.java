package org.nextples.releasemanagementservice.api.dto.response;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ErrorResponse {

    String code;
    String message;
    String details;
}
