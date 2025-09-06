package com.example.base_project.common.security;

import com.example.base_project.common.exception.UnauthorizedException;
import com.example.base_project.common.jwt.AbstractJwt;
import com.example.base_project.common.response.BaseResponseStatus;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class SecurityAppJwtFilter extends OncePerRequestFilter {
    private final AbstractJwt abstractJwt;
    private final List<String> filterIgnoredUriList;
    private final RequestMatcher appFilterUriMatcher = request ->
            request.getRequestURI() != null && request.getRequestURI().startsWith("/app/");
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain) throws ServletException, IOException {
        if (shouldNotFilter(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Header에서 Raw 토큰을 받아옴
        String token = getTokenFromAuthorizationHeader(request);
        if (token == null || token.isEmpty())  // 토큰 비었으면 UnauthorizedException 에러
            throw new UnauthorizedException(BaseResponseStatus.EMPTY_ACCESS_TOKEN);

        // App Uri가 맞고, 토큰도 유효할 경우
        if (appFilterUriMatcher.matches(request) && abstractJwt.isValidAccessJwt(token)) {
            UUID userUuid = abstractJwt.getUserUuidFromAccessToken(token);

            // Authentication 설정
            SecurityContextHolder.getContext().setAuthentication(createAuthentication(userUuid, token));
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // URI 매칭 결과 맞지 않거나 혹은 필터 제외 목록에 있는 경우 패스 처리
        return !appFilterUriMatcher.matches(request) || filterIgnoredUriList.stream().anyMatch(uri -> pathMatcher.match(uri, path));
    }

    private Authentication createAuthentication(UUID userUuid, String accessToken) {
        MDC.put("userUuid", userUuid.toString());
        return new UsernamePasswordAuthenticationToken(userUuid, accessToken, new ArrayList<>()); // UUID를 Principal로 설정
    }

    /**
     * Authorization Header에서 Bearer Token 추출
     *
     * @param httpServletRequest httpServletRequest
     * @return 추출된 토큰 (정보가 없는 경우 null)
     */
    private String getTokenFromAuthorizationHeader(HttpServletRequest httpServletRequest) {
        String accessToken = httpServletRequest.getHeader("Authorization");

        if (accessToken == null || accessToken.isEmpty()) {
            return null;
        }

        return accessToken.replaceAll("^Bearer( )*", "");
    }
}