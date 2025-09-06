package com.example.base_project.common.logging;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
@EnableConfigurationProperties(value = {HttpLoggingProperties.class})
public class HttpLoggingFilter extends OncePerRequestFilter {
    private final HttpLoggingProperties httpLoggingProperties;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected void doFilterInternal(
            @NotNull HttpServletRequest request,
            @NotNull HttpServletResponse response,
            @NotNull FilterChain filterChain) throws ServletException, IOException {

        // 로깅 비활성화 상태일 경우 req/res를 바로 넘겨서 계속 진행 처리
        if (!httpLoggingProperties.isEnabledLogging()) {
            filterChain.doFilter(request, response);
            return;
        }

        ContentCachingRequestWrapper cachingRequestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper cachingResponseWrapper = new ContentCachingResponseWrapper(response);

        // Logging Trace ID
        MDC.put("traceId", UUID.randomUUID().toString());

        long startTime = System.currentTimeMillis();
        filterChain.doFilter(cachingRequestWrapper, cachingResponseWrapper);
        long endTime = System.currentTimeMillis();

        // 처리 시간
        MDC.put("processingTime", String.valueOf((endTime - startTime) / 1000.0));

        try {
            // 로깅 비활성화 URI이 아닌 경우에만 로깅
            if (!isDisabledUri(cachingRequestWrapper.getRequestURI())) {
                loggingRequest(cachingRequestWrapper);
                loggingResponse(cachingResponseWrapper);
            }
        } catch (Exception e) {
            log.warn("[Logging] Failed to Logging", e);
        }

        cachingResponseWrapper.copyBodyToResponse();
        MDC.clear();
    }

    /**
     * Request에 대한 Logging
     *
     * @param request HttpServletRequest
     * @throws IOException InputStream 읽기에 실패할 경우
     */
    private void loggingRequest(ContentCachingRequestWrapper request) throws IOException {
        // Request 관련 정보를 MDC에 담음
        MDC.put("type", "request");
        MDC.put("method", request.getMethod());
        MDC.put("uri", request.getRequestURL().toString());
        MDC.put("remoteaddr", request.getRemoteAddr());
        MDC.put("contentType", request.getContentType());

        // Payload Logging
        if (request.getContentType() != null && MediaType.parseMediaType(request.getContentType()).equals(MediaType.APPLICATION_JSON) && request.getContentLength() > 0)
            log.info("{}", objectMapper.readTree(request.getContentAsByteArray()));
    }

    /**
     * Response에 대한 Logging
     *
     * @param response Response 정보
     * @throws IOException InputStream 읽기에 실패할 경우
     */
    private void loggingResponse(ContentCachingResponseWrapper response) throws IOException {
        MDC.put("type", "response");
        MDC.put("status", String.valueOf(response.getStatus()));
        MDC.put("contentType", response.getContentType());

        // Payload Logging
        if (response.getContentType() != null && MediaType.parseMediaType(response.getContentType()).equals(MediaType.APPLICATION_JSON) && response.getContentSize() > 0)
            log.info("{}", objectMapper.readTree(response.getContentAsByteArray()));
    }

    /**
     * 로깅 비활성화 URI인지 검증
     *
     * @param targetUri 검증 URI
     * @return 비활성화 URI 여부 (boolean)
     */
    private boolean isDisabledUri(String targetUri) {
        return httpLoggingProperties.getExcludeUris().stream().anyMatch(uri -> pathMatcher.match(uri, targetUri));
    }
}
