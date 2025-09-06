package com.example.base_project.common.utils;

import jakarta.servlet.http.Cookie;

public class CookieUtil {
    /**
     * 리셋 쿠키 생성
     *
     * @param cookieKey 리셋할 쿠키 키
     * @param path      Cookie Path
     * @return 리셋용 쿠키
     */
    public static Cookie createResetCookie(String cookieKey, String path) {
        Cookie cookie = new Cookie(cookieKey, null);
        cookie.setMaxAge(0);
        cookie.setPath(path != null ? path : "/");

        return cookie;
    }
}