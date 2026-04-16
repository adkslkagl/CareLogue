package com.example.CareLogue.global.auth.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;

    // 클라이언트가 헤더에 토큰을 담아 보낼 때 사용하는 키워드
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    /**
     * 사용자가 API를 요청할 때마다 이 메서드가 실행됩니다.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. 요청 헤더에서 JWT 토큰을 꺼냅니다.
        String token = resolveToken(request);

        // 2. 토큰이 존재하고, 유효한 토큰인지 검증합니다.
        if (StringUtils.hasText(token) && jwtProvider.validateToken(token)) {
            // 3. 유효하다면 토큰에서 유저 정보를 꺼내 스프링 시큐리티 영역(SecurityContext)에 저장합니다.
            // 이렇게 저장해두면 컨트롤러에서 @AuthenticationPrincipal로 유저 정보를 바로 꺼내 쓸 수 있습니다.
            Authentication authentication = jwtProvider.getAuthentication(token);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // 4. 다음 필터로 요청을 넘깁니다. (이 코드가 없으면 여기서 요청이 멈춰버립니다!)
        filterChain.doFilter(request, response);
    }

    /**
     * 헤더의 "Authorization: Bearer <토큰>" 형태에서 "Bearer "를 떼어내고 순수 토큰만 추출하는 메서드
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(7); // "Bearer " 글자(7글자) 이후의 진짜 토큰만 자름
        }
        return null;
    }
}
