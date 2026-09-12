package com.zerowaiting.zwapi.global.security;

import ch.qos.logback.core.joran.sanity.Pair;
import com.zerowaiting.zwapi.global.security.dto.CustomUserInfoDto;
import com.zerowaiting.zwapi.global.security.dto.TokenData;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.ZonedDateTime;
import java.util.Date;

@Component
@Slf4j
public class JwtUtil {

    private final SecretKey key;
    private final long accessTokenExpTime;
    private final long refreshTokenExpTime;

    public JwtUtil(
            @Value("${jwt.secret}") String secretKey,
            @Value("${jwt.access.expiration}") long accessTokenExpTime,
            @Value("${jwt.refresh.expiration}") long refreshTokenExpTime

    ) {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.accessTokenExpTime = accessTokenExpTime;
        this.refreshTokenExpTime = refreshTokenExpTime;
    }

    public Long getExpiredTime(long expireTime) {
        return System.currentTimeMillis() + 1000L * expireTime;
    }

    /**
     * Access Token 생성
     * @param info
     * @return Access Token String
     */
    public TokenData createAccessToken(CustomUserInfoDto info) {
        return new TokenData(createToken(info, accessTokenExpTime), getExpiredTime(accessTokenExpTime));
    }

    public TokenData createRefreshToken(CustomUserInfoDto info) {
        return new TokenData(createToken(info, refreshTokenExpTime), getExpiredTime(refreshTokenExpTime));
    }

    /**
     *
     * JWT 생성
     * @param info
     * @param expireTime
     * @return Access Token String
     */
    private String createToken(CustomUserInfoDto info, long expireTime) {

        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime tokenValidity = now.plusSeconds(expireTime);

        // 1. 공통 부분 먼저 생성
        var builder = Jwts.builder()
                .claim("id", info.getId())
                .subject(info.getEmail())
                .issuedAt(Date.from(now.toInstant()))
                .expiration(Date.from(tokenValidity.toInstant()))
                .signWith(key);

        // 2. 조건에 따른 추가 설정
        if (info.getRole() != null) {
            builder.claim("role", info.getRole().getCode());
        }

        // 3. 최종 빌드 및 반환
        return builder.compact();
    }



    public Long getUserId(String token) {
        return parseClaims(token).get("id", Long.class);
    }

    public String getRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.security.SecurityException | MalformedJwtException e) {
            log.info("Invalid JWT Token", e);
        } catch (ExpiredJwtException e) {
            log.info("Expired JWT Token", e);
        } catch (UnsupportedJwtException e) {
            log.info("Unsupported JWT Token", e);
        } catch (IllegalArgumentException e) {
            log.info("JWT claims string is empty.", e);
        }
        return false;
    }

    public Claims parseClaims(String accessToken) {
        try {
            return Jwts.parser().verifyWith(key).build().parseSignedClaims(accessToken).getPayload();
        } catch (ExpiredJwtException e) {
            return e.getClaims();
        }
    }
}
