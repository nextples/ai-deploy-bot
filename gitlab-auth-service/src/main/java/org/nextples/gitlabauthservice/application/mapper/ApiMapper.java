package org.nextples.gitlabauthservice.application.mapper;

import org.nextples.gitlabauthservice.api.dto.response.CreateLinkResponse;
import org.nextples.gitlabauthservice.api.dto.response.LinkRequestStatusResponse;
import org.nextples.gitlabauthservice.api.dto.response.LinkStatusResponse;
import org.nextples.gitlabauthservice.api.dto.response.ResolveTokenResponse;
import org.nextples.gitlabauthservice.api.dto.response.UnlinkResponse;
import org.nextples.gitlabauthservice.domain.model.GitlabAccountLink;
import org.nextples.gitlabauthservice.domain.model.GitlabLinkRequest;
import org.nextples.gitlabauthservice.domain.model.ResolvedAccessToken;
import org.springframework.stereotype.Component;

@Component
public class ApiMapper {

    public CreateLinkResponse toCreateLinkResponse(GitlabLinkRequest request, String linkUrl) {
        return new CreateLinkResponse(request.id(), request.telegramUserId(), request.status().name(), linkUrl);
    }

    public LinkRequestStatusResponse toLinkRequestStatusResponse(GitlabLinkRequest request) {
        return new LinkRequestStatusResponse(
                request.id(),
                request.telegramUserId(),
                request.status().name(),
                request.expiresAt(),
                request.failureCode(),
                request.failureReason()
        );
    }

    public LinkStatusResponse toLinkStatusResponse(GitlabAccountLink link) {
        return new LinkStatusResponse(
                link.telegramUserId(),
                link.gitlabUserId(),
                link.gitlabUsername(),
                link.status().name(),
                link.scopeRaw(),
                link.expiresAt(),
                link.updatedAt()
        );
    }

    public ResolveTokenResponse toResolveTokenResponse(ResolvedAccessToken token) {
        return new ResolveTokenResponse(
                token.telegramUserId(),
                token.gitlabUserId(),
                token.gitlabUsername(),
                token.accessToken(),
                token.expiresAt(),
                token.scopeRaw()
        );
    }

    public UnlinkResponse toUnlinkResponse(String telegramUserId, String status) {
        return new UnlinkResponse(telegramUserId, status);
    }
}
