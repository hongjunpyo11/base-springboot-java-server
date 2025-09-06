package com.example.base_project.common.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;

import java.time.Duration;
import java.util.Date;
import java.util.UUID;

@AllArgsConstructor
public abstract class AbstractJwt {
    private final AbstractJwtProperties jwtProperties;

    private static final String JWT_USER_ID_CLAIM_KEY = "userId";


    /**
     * Access JWT 생성
     *
     * @param userUuid 사용자 UUID
     * @return Access JWT String
     */
    public String createAccessJwt(UUID userUuid) {
        Date now = new Date();
        return Jwts.builder()
                .header()
                .type("jwt")
                .and()
                .claim(JWT_USER_ID_CLAIM_KEY, userUuid.toString())
                .issuedAt(now)
                .expiration(new Date(System.currentTimeMillis() + Duration.ofMinutes(jwtProperties.getAccessTokenExpiredMinutes()).toMillis()))
                .signWith(Keys.hmacShaKeyFor(jwtProperties.getAccessSecretKey().getBytes()))
                .compact();
    }

    /**
     * Refresh JWT 생성
     *
     * @param userUuid 사용자 UUID
     * @return Refresh JWT String
     */
    public String createRefreshJwt(UUID userUuid) {
        // Refresh Secret Key가 설정되지 않으면 null 반환
        if (jwtProperties.getRefreshSecretKey() == null) return null;

        Date now = new Date();
        return Jwts.builder()
                .header()
                .type("jwt")
                .and()
                .claim(JWT_USER_ID_CLAIM_KEY, userUuid.toString())
                .issuedAt(now)
                .expiration(new Date(System.currentTimeMillis() + Duration.ofMinutes(jwtProperties.getRefreshTokenExpiredMinutes()).toMillis()))
                .signWith(Keys.hmacShaKeyFor(jwtProperties.getRefreshSecretKey().getBytes()))
                .compact();
    }

    /**
     * Access Token 유효성 검증
     *
     * @param accessToken 검증할 JWT 토큰
     * @return boolean
     */
    public boolean isValidAccessJwt(String accessToken) {
        try {
            Jwts.parser()
                    .verifyWith(Keys.hmacShaKeyFor(jwtProperties.getAccessSecretKey().getBytes()))
                    .build()
                    .parseSignedClaims(accessToken)
                    .getPayload();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Refresh Token 유효성 검증
     *
     * @param refreshToken 검증할 JWT 토큰
     * @return boolean
     */
    public boolean isValidRefreshJwt(String refreshToken) {
        // Refresh Secret Key 정보가 없으면 무조건 false (비활성화)
        if (jwtProperties.getRefreshSecretKey() == null) return false;

        try {
            Jwts.parser()
                    .verifyWith(Keys.hmacShaKeyFor(jwtProperties.getRefreshSecretKey().getBytes()))
                    .build()
                    .parseSignedClaims(refreshToken)
                    .getPayload();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Access JWT Claims 얻기
     *
     * @param accessToken Claims를 얻을 AccessToken
     * @return Claims
     * @throws UnsupportedJwtException  미지원 JWT 에러
     * @throws MalformedJwtException    손상된 JWT 에러
     * @throws ExpiredJwtException      만료된 JWT 에러
     * @throws IllegalArgumentException 잘못된 값 에러
     */
    public Claims getAccessJwtClaims(String accessToken) throws UnsupportedJwtException, MalformedJwtException, ExpiredJwtException, IllegalArgumentException {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(jwtProperties.getAccessSecretKey().getBytes()))
                .build()
                .parseSignedClaims(accessToken)
                .getPayload();
    }

    /**
     * Refresh JWT Claims 얻기
     *
     * @param refreshToken Claims를 얻을 Refresh Token
     * @return Claims
     * @throws UnsupportedJwtException  미지원 JWT 에러
     * @throws MalformedJwtException    손상된 JWT 에러
     * @throws ExpiredJwtException      만료된 JWT 에러
     * @throws IllegalArgumentException 잘못된 값 에러
     */
    public Claims getRefreshJwtClaims(String refreshToken) throws UnsupportedJwtException, MalformedJwtException, ExpiredJwtException, IllegalArgumentException {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(jwtProperties.getRefreshSecretKey().getBytes()))
                .build()
                .parseSignedClaims(refreshToken)
                .getPayload();
    }

    /**
     * 사용자 Long ID 추출
     *
     * @param accessToken 토큰
     * @return 추출된 Long ID
     */
    public Long getUserIdByAccessToken(String accessToken) {
        Claims claims = getAccessJwtClaims(accessToken);
        return claims.get(AbstractJwt.JWT_USER_ID_CLAIM_KEY, Long.class);
    }

    /**
     * Access Token에서 사용자 UUID 얻기
     *
     * @param accessToken 사용자 UUID를 얻을 AccessToken
     * @return UUID
     */
    public UUID getUserUuidFromAccessToken(String accessToken) {
        Claims claims = getAccessJwtClaims(accessToken); // getAccessJwtClaims 메서드 사용
        String userUuidString = claims.get(JWT_USER_ID_CLAIM_KEY, String.class); // UUID를 String으로 읽기
        return UUID.fromString(userUuidString); // String을 UUID로 변환
    }

    /**
     * Refresh Token 만료 시간 설정 가져오기 (분 단위)
     *
     * @return Refresh Token 만료시간 (분)
     */
    public long getRefreshTokenExpiredMinutes() {
        return jwtProperties.getRefreshTokenExpiredMinutes();
    }
}
