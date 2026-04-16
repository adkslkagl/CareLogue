package com.example.CareLogue.domain.user.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "users") // "user"는 DB 예약어인 경우가 많아 "users"로 씁니다.
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String provider; // "google" 또는 "kakao"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private String providerId;

    // JWT Refresh Token 저장용 (나중에 Redis로 옮길 수도 있지만 기본적으로 DB에 둡니다)
    private String refreshToken;

    @Builder
    public User(String name, String email, String provider, String providerId, Role role) {
        this.name = name;
        this.email = email;
        this.providerId = providerId;
        this.provider = provider;
        this.role = role;
    }

    // 소셜 로그인 시 이름이 변경되었을 때 업데이트하는 메서드
    public User update(String name) {
        this.name = name;
        return this;
    }

    // Refresh Token 업데이트 메서드
    public void updateRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
