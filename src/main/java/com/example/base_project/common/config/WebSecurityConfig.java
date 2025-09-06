package com.example.base_project.common.config;

import com.example.base_project.common.jwt.UserJwt;
import com.example.base_project.common.security.SecurityAppJwtFilter;
import com.example.base_project.common.security.SecurityExceptionHandler;
import com.example.base_project.common.security.SecurityJwtExceptionFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Collections;
import java.util.List;

@Slf4j
@EnableWebSecurity
@RequiredArgsConstructor
@Configuration
@EnableMethodSecurity(securedEnabled = true)
@EnableConfigurationProperties(value = {WebSecurityProperties.class})
public class WebSecurityConfig {
    private final ObjectMapper objectMapper;
    private final UserJwt userJwt;
    private final WebSecurityProperties webSecurityProperties;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    /**
     * User JWT FilterChain Bean (/app/**)
     *
     * @param httpSecurity Http Security 객체
     * @return JWT SecurityFilterChain
     * @throws Exception Exception
     */
    @Bean
    public SecurityFilterChain appJwtFilterChain(HttpSecurity httpSecurity) throws Exception {
        SecurityExceptionHandler securityExceptionHandler = new SecurityExceptionHandler(objectMapper);
        List<String> filterIgnoredUriList = webSecurityProperties.getSecurityIgnoreUris();

        return httpSecurity.securityMatcher("/app/**")
                .csrf(AbstractHttpConfigurer::disable)
                // Form 로그인은 비활성화
                .formLogin(AbstractHttpConfigurer::disable)
                // 필터 제외 목록 URI를 빼고는 모두 인증 필요하도록 설정
                .authorizeHttpRequests(authorizationManagerRequestMatcherRegistry -> {
                    filterIgnoredUriList.forEach(
                            uri -> authorizationManagerRequestMatcherRegistry
                                    .requestMatchers(uri).permitAll()
                    );
                    authorizationManagerRequestMatcherRegistry
                            .anyRequest().authenticated();
                })
                // CORS 설정
                .cors(httpSecurityCorsConfigurer -> httpSecurityCorsConfigurer.configurationSource(corsConfigurationSource()))
                // 세션 정책
                .sessionManagement(httpSecuritySessionManagementConfigurer -> httpSecuritySessionManagementConfigurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // JWT 필터
                .addFilterBefore(new SecurityAppJwtFilter(userJwt, filterIgnoredUriList), UsernamePasswordAuthenticationFilter.class)
                // JWT 오류 검증 필터
                .addFilterBefore(new SecurityJwtExceptionFilter(objectMapper), SecurityAppJwtFilter.class)
                // 인증 오류 필터
                .exceptionHandling(httpSecurityExceptionHandlingConfigurer -> httpSecurityExceptionHandlingConfigurer
                        .authenticationEntryPoint(securityExceptionHandler)
                        .accessDeniedHandler(securityExceptionHandler))
                .build();
    }

    /**
     * Swagger Security Filter Chain (/swagger-ui.html, /swagger-ui/**, /api-docs/**)
     *
     * @param httpSecurity Http Security 객체
     * @return Swagger SecurityFilterChain
     * @throws Exception Exception
     */
    @Bean
    @Order(1)
    public SecurityFilterChain swaggerFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity.securityMatcher("/swagger-ui.html", "/swagger-ui/**", "/api-docs/**", "/v3/api-docs/**")
                .formLogin(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        authorizationManagerRequestMatcherRegistry -> authorizationManagerRequestMatcherRegistry
                                .anyRequest().hasRole("SWAGGER")
                )
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    /**
     * Swagger User 설정
     *
     * @return InMemoryUserDetailsManager For Swagger
     */
    @Bean
    public InMemoryUserDetailsManager swaggerUserDetailsManager() {
        UserDetails userDetails = User.withUsername(webSecurityProperties.getSwagger().getUsername())
                .password(bCryptPasswordEncoder.encode(webSecurityProperties.getSwagger().getPassword()))
                .roles("SWAGGER")
                .build();

        return new InMemoryUserDetailsManager(userDetails);
    }

    /**
     * CORS 설정
     *
     * @return CorsConfigurationSource
     */
    public CorsConfigurationSource corsConfigurationSource() {
        return request -> {
            CorsConfiguration configuration = new CorsConfiguration();
            configuration.setAllowedHeaders(Collections.singletonList("*"));
            configuration.setAllowedMethods(Collections.singletonList("*"));

            // CORS 도메인 목록이 비어있지 않다면 특정 도메인만 CORS 허용
            if (!webSecurityProperties.getCorsAllowDomains().isEmpty()) {
                configuration.setAllowedOriginPatterns(webSecurityProperties.getCorsAllowDomains());
            }
            // 그렇지 않은 경우 CORS Origin 제한 해제
            else {
                configuration.setAllowedOriginPatterns(Collections.singletonList("*"));
            }

            configuration.setAllowCredentials(true);
            return configuration;
        };
    }
}
