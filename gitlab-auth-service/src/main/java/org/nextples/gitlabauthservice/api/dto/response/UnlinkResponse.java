package org.nextples.gitlabauthservice.api.dto.response;

public record UnlinkResponse(
        String telegramUserId,
        String status
) {
}
