package com.example.base_project.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "security")
@Getter
@Setter
public class WebSecurityProperties {
    // Allowed CORS Domains
    private List<String> corsAllowDomains = new ArrayList<>();

    // Ignore Security Uris
    private List<String> securityIgnoreUris = new ArrayList<>();

    // Swagger Auth
    private SwaggerProperties swagger;

    @Getter
    @Setter
    public static class SwaggerProperties {
        public String username;
        public String password;
    }
}