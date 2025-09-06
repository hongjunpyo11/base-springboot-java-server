package com.example.base_project.common.security;

import com.example.base_project.common.exception.BaseException;
import com.example.base_project.common.response.BaseResponseStatus;
import com.example.base_project.common.utils.ResponseUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
public class SecurityJwtExceptionFilter extends OncePerRequestFilter {
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(@org.jetbrains.annotations.NotNull HttpServletRequest request, @org.jetbrains.annotations.NotNull HttpServletResponse response, @org.jetbrains.annotations.NotNull FilterChain filterChain) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        }
        // 만료 에러 처리
        catch (ExpiredJwtException expiredJwtException) {
            log.info("SecurityJwtExceptionFilter - ExpiredJwtException occured.");
            ResponseUtil.createExceptionResponse(401, BaseResponseStatus.EXPIRED_ACCESS_TOKEN, response, objectMapper);
        } catch (BaseException e) {
            log.warn("SecurityJwtExceptionFilter Application Exception occured.", e);
            ResponseUtil.createExceptionResponse(e.getStatus().getCode(), e.getStatus(), response, objectMapper);
        }
    }
}