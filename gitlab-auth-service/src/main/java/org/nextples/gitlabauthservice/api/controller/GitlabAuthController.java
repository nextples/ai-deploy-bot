package org.nextples.gitlabauthservice.api.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.nextples.gitlabauthservice.api.dto.request.CreateLinkRequest;
import org.nextples.gitlabauthservice.api.dto.request.RefreshTokenRequest;
import org.nextples.gitlabauthservice.api.dto.request.ResolveTokenRequest;
import org.nextples.gitlabauthservice.api.dto.response.CreateLinkResponse;
import org.nextples.gitlabauthservice.api.dto.response.LinkRequestStatusResponse;
import org.nextples.gitlabauthservice.api.dto.response.LinkStatusResponse;
import org.nextples.gitlabauthservice.api.dto.response.ResolveTokenResponse;
import org.nextples.gitlabauthservice.api.dto.response.UnlinkResponse;
import org.nextples.gitlabauthservice.application.mapper.ApiMapper;
import org.nextples.gitlabauthservice.application.service.GitlabAuthFacade;
import org.nextples.gitlabauthservice.common.util.ApiPaths;
import org.nextples.gitlabauthservice.config.GitlabAuthProperties;
import org.nextples.gitlabauthservice.domain.model.GitlabLinkRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping(ApiPaths.API_BASE)
public class GitlabAuthController {

    private final GitlabAuthFacade facade;
    private final ApiMapper apiMapper;
    private final GitlabAuthProperties properties;

    public GitlabAuthController(GitlabAuthFacade facade, ApiMapper apiMapper, GitlabAuthProperties properties) {
        this.facade = facade;
        this.apiMapper = apiMapper;
        this.properties = properties;
    }

    @PostMapping("/links/create")
    public ResponseEntity<CreateLinkResponse> createLink(@Valid @RequestBody CreateLinkRequest request) {
        GitlabLinkRequest linkRequest = facade.createLinkRequest(request.getTelegramUserId());
        String linkUrl = properties.getExternalBaseUrl() + "/api/v1/oauth/start?token=" + linkRequest.linkToken();
        return ResponseEntity.status(HttpStatus.CREATED).body(apiMapper.toCreateLinkResponse(linkRequest, linkUrl));
    }

    @GetMapping("/oauth/start")
    public ResponseEntity<Void> startOAuth(@RequestParam String token) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(facade.prepareOAuthRedirect(token)))
                .build();
    }

    @GetMapping(value = "/oauth/callback", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> callback(
            @RequestParam String state,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String error,
            @RequestParam(name = "error_description", required = false) String errorDescription
    ) {
        String message = facade.handleCallback(state, code, error, errorDescription);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_HTML_VALUE)
                .body("<html><body><h1>GitLab Auth</h1><p>" + message + "</p></body></html>");
    }

    @GetMapping("/links/{telegramUserId}")
    public LinkStatusResponse getLinkStatus(@PathVariable String telegramUserId) {
        return apiMapper.toLinkStatusResponse(facade.getLinkStatus(telegramUserId));
    }

    @GetMapping("/link-requests/{linkRequestId}")
    public LinkRequestStatusResponse getLinkRequest(@PathVariable UUID linkRequestId) {
        return apiMapper.toLinkRequestStatusResponse(facade.getLinkRequest(linkRequestId));
    }

    @PostMapping("/tokens/resolve")
    public ResolveTokenResponse resolve(@Valid @RequestBody ResolveTokenRequest request) {
        return apiMapper.toResolveTokenResponse(facade.resolveAccessToken(request.getTelegramUserId(), request.getRequiredScopes()));
    }

    @PostMapping("/tokens/refresh")
    public ResolveTokenResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return apiMapper.toResolveTokenResponse(facade.forceRefresh(request.getTelegramUserId()));
    }

    @DeleteMapping("/links/{telegramUserId}")
    public UnlinkResponse unlink(@PathVariable String telegramUserId) {
        return apiMapper.toUnlinkResponse(telegramUserId, facade.unlink(telegramUserId).status().name());
    }
}
