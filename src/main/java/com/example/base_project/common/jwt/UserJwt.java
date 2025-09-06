package com.example.base_project.common.jwt;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
@Component
@EnableConfigurationProperties(value = { UserJwtProperties.class } )
public class UserJwt extends AbstractJwt {
    public UserJwt(UserJwtProperties userJwtProperties) {
        super(userJwtProperties);
    }
}