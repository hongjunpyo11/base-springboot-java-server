package com.example.base_project.common.jwt;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public abstract class AbstractJwtProperties {
    private String accessSecretKey;
    private String refreshSecretKey;
    private long accessTokenExpiredMinutes;
    private long refreshTokenExpiredMinutes;
}
