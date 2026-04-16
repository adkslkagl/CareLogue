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
    private final RedisService redisService; // (추가) 레디스 서비스 호출

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = (String) oAuth2User.getAttributes().get("email");
        String uniqueId = (String) oAuth2User.getAttributes().get("sub");
        String role = authentication.getAuthorities().iterator().next().getAuthority();

        // 1. Access Token & Refresh Token 둘 다 생성
        String accessToken = jwtProvider.createAccessToken(email, role);
        String refreshToken = jwtProvider.createRefreshToken(email);

        // 2. Refresh Token을 레디스에 저장 (TTL: 14일)
        redisService.saveRefreshToken(email, refreshToken, jwtProvider.getRefreshTokenValidityTime());

        // 3. 토큰 전달 (프론트엔드로 리다이렉트)
        // 실제 운영에서는 Refresh Token은 HttpOnly 쿠키로 담아 보내는 것이 가장 안전합니다.
        // 현재는 테스트를 위해 URL에 쿼리 파라미터로 두 토큰을 모두 보냅니다.
        String targetUrl = UriComponentsBuilder.fromUriString("/loginSuccess")
                .queryParam("accessToken", accessToken)
                .queryParam("refreshToken", refreshToken)
                .queryParam("email", email)
                .queryParam("uniqueId", uniqueId)

                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}