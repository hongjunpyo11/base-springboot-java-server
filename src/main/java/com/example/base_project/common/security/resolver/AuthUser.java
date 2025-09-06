package com.example.base_project.common.security.resolver;

import io.swagger.v3.oas.annotations.media.Schema;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
@Schema(hidden = true)
public @interface AuthUser {
    // 인증 필수 여부 (즉, 로그인 필수 여부)
    boolean required() default true;
}
