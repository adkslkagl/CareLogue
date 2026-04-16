package com.example.CareLogue.global.auth.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisService {

    // 우리가 설정한 레디스와 통신하게 해주는 스프링 내장 템플릿
    private final StringRedisTemplate stringRedisTemplate;

    // Refresh Token 저장 (이메일을 키값으로, 토큰을 밸류로 저장 + 유효기간 설정)
    public void saveRefreshToken(String email, String refreshToken, long durationMillis) {
        stringRedisTemplate.opsForValue().set(
                email,
                refreshToken,
                Duration.ofMillis(durationMillis) // 이 시간이 지나면 레디스에서 자동 삭제됨 (TTL)
        );
    }

    // Refresh Token 조회
    public String getRefreshToken(String email) {
        return stringRedisTemplate.opsForValue().get(email);
    }

    // Refresh Token 삭제 (로그아웃 시 사용)
    public void deleteRefreshToken(String email) {
        stringRedisTemplate.delete(email);
    }
}
