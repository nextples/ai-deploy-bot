package org.nextples.releasemanagementservice.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InitiateReleaseRequest {

    @NotBlank
    private String environment;

    private String actorTelegramUserId;

    private String chatId;
}
