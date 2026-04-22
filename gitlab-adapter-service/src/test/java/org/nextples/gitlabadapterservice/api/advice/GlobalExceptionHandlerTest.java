package org.nextples.gitlabadapterservice.api.advice;

import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.common.util.RequestAttributeNames;
import org.nextples.gitlabadapterservice.domain.exception.GitLabClientException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldMapGitLabExceptionToErrorResponse() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(RequestAttributeNames.CORRELATION_ID, "corr-1");
        GitLabClientException exception = new GitLabClientException(
                ErrorCodes.GITLAB_FORBIDDEN,
                "GitLab access is forbidden",
                "project is protected",
                HttpStatus.FORBIDDEN
        );

        var response = handler.handleGitLabClientException(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(ErrorCodes.GITLAB_FORBIDDEN);
        assertThat(response.getBody().getCorrelationId()).isEqualTo("corr-1");
        assertThat(response.getBody().getDetails()).isEqualTo("project is protected");
    }
}
