package com.example.CareLogue.global.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Collections;
import java.util.Date;

@Slf4j
@Component
public class JwtProvider {

    private final SecretKey key;
    private final long accessTokenValidityTime;
    private final long refreshTokenValidityTime;

    // application.yml에서 비밀키와 만료시간을 가져와서 암호화 키(SecretKey) 객체로 만듭니다.
    public JwtProvider(
            @Value("${jwt.secret}") String secretKey,
            @Value("${jwt.access-token-validity-in-milliseconds}") long accessTokenValidityTime,
            @Value("${jwt.refresh-token-validity-in-milliseconds}") long refreshTokenValidityTime) {

        // 🚀 수정된 부분: Base64 디코딩 대신 일반 문자열의 byte를 그대로 사용합니다.
        // 만약 yml의 키가 Base64 형식이 아니라면 아래 방식이 정답입니다.
        byte[] keyBytes = secretKey.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        this.key = Keys.hmacShaKeyFor(keyBytes);

        this.accessTokenValidityTime = accessTokenValidityTime;
        this.refreshTokenValidityTime = refreshTokenValidityTime;
    }

    /**
     * 1. Access Token 생성
     * 유저의 이메일과 권한(Role)을 담아 토큰을 만듭니다.
     */
    public String createAccessToken(String email, String role) {
        long now = (new Date()).getTime();
        Date validity = new Date(now + this.accessTokenValidityTime);

        return Jwts.builder()
                .subject(email) // 토큰의 주인 (이메일)
                .claim("role", role) // 추가 정보 (권한)
                .signWith(key) // 내 비밀키로 서명 (위조 방지)
                .expiration(validity) // 만료 시간 설정
                .compact(); // 토큰 압축 및 생성
    }

    public String createRefreshToken(String email) {
        long now = (new Date()).getTime();
        Date validity = new Date(now + this.refreshTokenValidityTime);

        return Jwts.builder()
                .subject(email)
                .signWith(key)
                .expiration(validity)
                .compact();
    }

    public long getRefreshTokenValidityTime() {
        return this.refreshTokenValidityTime;
    }

    /**
     * 2. 토큰에서 인증 정보(Authentication) 추출
     * 이 정보가 SecurityContext에 저장되어 "이 사용자는 로그인됨"을 증명합니다.
     */
    public Authentication getAuthentication(String token) {
        // 토큰을 열어서 안에 있는 정보(Claims)를 꺼냅니다.
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String email = claims.getSubject();
        String role = claims.get("role", String.class);

        // 스프링 시큐리티가 이해할 수 있는 형태의 유저 객체로 변환합니다.
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role);
        User principal = new User(email, "", Collections.singleton(authority));

        return new UsernamePasswordAuthenticationToken(principal, token, Collections.singleton(authority));
    }

    /**
     * 3. 토큰 유효성 검증
     * 토큰이 조작되지 않았는지, 유효기간이 지났는지 검사합니다.
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.security.SecurityException | MalformedJwtException e) {
            log.info("잘못된 JWT 서명입니다.");
        } catch (ExpiredJwtException e) {
            log.info("만료된 JWT 토큰입니다.");
        } catch (UnsupportedJwtException e) {
            log.info("지원되지 않는 JWT 토큰입니다.");
        } catch (IllegalArgumentException e) {
            log.info("JWT 토큰이 잘못되었습니다.");
        }
        return false;
    }
}
