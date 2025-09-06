package com.example.base_project.common.config;

import com.example.base_project.common.security.resolver.AuthUserResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    private final AuthUserResolver authUserResolver;
    private final WebSecurityProperties webSecurityProperties;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 모든 경로에 앞으로 만들 모든 CORS 정보를 적용한다
        CorsRegistration corsRegistration = registry.addMapping("/**")
                // 모든 HTTP Method를 허용한다.
                // HTTP 요청의 Header에 어떤 값이든 들어갈 수 있도록 허용한다.
                .allowedHeaders("*")
                // 자격증명 사용을 허용한다.
                // 해당 옵션 사용시 allowedOrigins를 * (전체)로 설정할 수 없다.
                .allowCredentials(true);

        // CORS 허용 도메인 목록이 비어있지 않다면
        if (!webSecurityProperties.getCorsAllowDomains().isEmpty()) {
            // 지정된 도메인만 허용
            corsRegistration.allowedOrigins(webSecurityProperties.getCorsAllowDomains().toArray(String[]::new));
        }
        // 비어있다면 전체 허용
        else {
            corsRegistration.allowedOriginPatterns("*");
        }
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.addAll(List.of(new HandlerMethodArgumentResolver[]{authUserResolver}));
    }
}
