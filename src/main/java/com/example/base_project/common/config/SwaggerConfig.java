package com.example.base_project.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@RequiredArgsConstructor
@Configuration
public class SwaggerConfig {
    @Bean
    public GroupedOpenApi chatOpenApi() {
        String[] paths = {"/**"};

        return GroupedOpenApi.builder()
                .group("BASE API v1")
                .pathsToMatch(paths)
                .build();
    }

    @Bean
    public OpenAPI openAPI() {
        Info info = new Info().version("v1")
                .title("어반웰스 API v1")
                .description("어반웰스 API v1");

        SecurityRequirement securityRequirement = new SecurityRequirement();
        securityRequirement.addList("Access Token");

        Components components = new Components()
                .addSecuritySchemes("Access Token", new SecurityScheme()
                        .name("Access Token")
                        .type(SecurityScheme.Type.HTTP)
                        .in(SecurityScheme.In.HEADER)
                        .scheme("bearer")
                        .bearerFormat("JWT"))
                .addSecuritySchemes("Refresh Token", new SecurityScheme()
                        .name("refreshToken")
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.COOKIE));

        List<Server> serverList = List.of(new Server().url("/").description("Default"));
        return new OpenAPI()
                .servers(serverList)
                .info(info)
                .addSecurityItem(securityRequirement)
                .components(components);
    }
}
