package com.example.CareLogue.global.auth.oauth2;

import com.example.CareLogue.global.auth.jwt.JwtProvider;
import com.example.CareLogue.global.auth.redis.RedisService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtProvider jwtProvider;
    private final RedisService redisService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = (String) oAuth2User.getAttributes().get("email");
        String uniqueId = (String) oAuth2User.getAttributes().get("sub");
        String role = authentication.getAuthorities().iterator().next().getAuthority();

        // 1. 토큰 생성 (쿠키 적용 전이라 각각 String으로 받음)
        // 만약 여기서 "필요한 타입: Tokens" 에러가 나면
        // Tokens tokens = jwtProvider.createAllTokens(email, role); 로 바꿔야 합니다.
        String accessToken = jwtProvider.createAccessToken(email, role);
        String refreshToken = jwtProvider.createRefreshToken(email);

        // 2. Redis에 Refresh Token 저장
        redisService.saveRefreshToken(email, refreshToken, jwtProvider.getRefreshTokenValidityTime());

        // 3. 모든 정보를 URL 파라미터로 전달 (쿠키 사용 안 하던 시절)
        String targetUrl = UriComponentsBuilder.fromUriString("http://localhost:8081/loginSuccess")
                .queryParam("accessToken", accessToken)
                .queryParam("refreshToken", refreshToken)
                .queryParam("email", email)
                .queryParam("uniqueId", uniqueId)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}