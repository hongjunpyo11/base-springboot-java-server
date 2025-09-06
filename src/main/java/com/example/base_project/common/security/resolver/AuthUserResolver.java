package com.example.base_project.common.security.resolver;

import com.example.base_project.common.entity.BaseEntity;
import com.example.base_project.common.exception.InternalServerErrorException;
import com.example.base_project.common.exception.UnauthorizedException;
import com.example.base_project.common.response.BaseResponseStatus;
import com.example.base_project.domains.user.UserService;
import com.example.base_project.entity.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
@AllArgsConstructor
public class AuthUserResolver implements HandlerMethodArgumentResolver {
    private final UserService userService;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        AuthUser authUser = parameter.getParameterAnnotation(AuthUser.class);
        if (authUser == null) return false;
        return parameter.getParameterType().equals(User.class);
    }

    @Override
    public User resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, @NotNull NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        AuthUser authUser = parameter.getParameterAnnotation(AuthUser.class);
        if (authUser == null) {
            log.error("[{}] AuthUserResolver Annotation Null", mavContainer.getViewName());
            throw new InternalServerErrorException(BaseResponseStatus.SERVER_ERROR);
        }

        // 인증 정보 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 인증이 필요하지 않고, 인증 객체의 타입이 익명 사용자라면
        if (!authUser.required() && authentication instanceof AnonymousAuthenticationToken) return null;

        // UserAuthToken 가져오기
        UsernamePasswordAuthenticationToken authenticationToken = getUserAuthToken(authentication);

        // 인증 정보 토큰이 null이라면
        if (authenticationToken == null)
            // 잘못된 JWT
            throw new UnauthorizedException(BaseResponseStatus.INVALID_ACCESS_TOKEN);

        // UserService로 유저 찾기
        Optional<User> user = userService.findByUuidAndStatus(UUID.fromString(authenticationToken.getName()), BaseEntity.Status.ACTIVE);

        if (user.isEmpty())
            // 잘못된 JWT
            throw new UnauthorizedException(BaseResponseStatus.INVALID_ACCESS_TOKEN);

        // 유저 반환
        return user.get();
    }

    /**
     * 사용자 인증 토큰 얻기
     *
     * @param authentication 사용자 인증 정보
     * @return 사용자 인증 토큰 or null
     */
    @Nullable
    private static UsernamePasswordAuthenticationToken getUserAuthToken(Authentication authentication) {
        UsernamePasswordAuthenticationToken authenticationToken = null;

        if (authentication != null) {
            Object principal = authentication.getPrincipal();

            if (principal == null) throw new UnauthorizedException(BaseResponseStatus.INVALID_ACCESS_TOKEN);

            if (authentication instanceof UsernamePasswordAuthenticationToken)
                authenticationToken = (UsernamePasswordAuthenticationToken) authentication;
        }

        return authenticationToken;
    }
}
