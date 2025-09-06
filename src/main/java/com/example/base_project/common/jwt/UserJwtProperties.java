package com.example.base_project.common.jwt;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@ConfigurationProperties(prefix = "jwt.user")
public class UserJwtProperties extends AbstractJwtProperties {
    public UserJwtProperties(String accessSecretKey, String refreshSecretKey, long accessTokenExpiredMinutes, long refreshTokenExpiredMinutes) {
        super(accessSecretKey, refreshSecretKey, accessTokenExpiredMinutes, refreshTokenExpiredMinutes);
    }
}