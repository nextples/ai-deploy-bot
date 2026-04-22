package org.nextples.gitlabadapterservice.common.logging;

import org.nextples.gitlabadapterservice.common.util.GitLabHeaderNames;
import org.nextples.gitlabadapterservice.common.util.RequestAttributeNames;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String MDC_KEY = "correlationId";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String correlationId = resolveCorrelationId(request);
        request.setAttribute(RequestAttributeNames.CORRELATION_ID, correlationId);
        response.setHeader(GitLabHeaderNames.X_CORRELATION_ID, correlationId);
        MDC.put(MDC_KEY, correlationId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    private String resolveCorrelationId(HttpServletRequest request) {
        String headerValue = request.getHeader(GitLabHeaderNames.X_CORRELATION_ID);
        return StringUtils.hasText(headerValue) ? headerValue : UUID.randomUUID().toString();
    }
}
