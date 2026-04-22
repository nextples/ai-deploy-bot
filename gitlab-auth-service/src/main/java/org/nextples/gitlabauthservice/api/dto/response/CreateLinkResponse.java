package org.nextples.gitlabauthservice.api.dto.response;

import java.util.UUID;

public record CreateLinkResponse(
        UUID linkRequestId,
        String telegramUserId,
        String status,
        String linkUrl
) {
}
