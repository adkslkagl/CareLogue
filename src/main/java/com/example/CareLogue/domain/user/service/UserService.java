package com.example.CareLogue.domain.user.service;

import com.example.CareLogue.domain.email.service.EmailVerificationService;
import com.example.CareLogue.domain.user.dto.LoginRequestDto;
import com.example.CareLogue.domain.user.dto.LoginResponseDto;
import com.example.CareLogue.domain.user.dto.UserSignUpDto;
import com.example.CareLogue.domain.user.entity.Role;
import com.example.CareLogue.domain.user.entity.User;
import com.example.CareLogue.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;
    // ... 기존 import에 JwtProvider 추가 필수!
    private final com.example.CareLogue.global.auth.jwt.JwtProvider jwtProvider;

    public LoginResponseDto login(LoginRequestDto loginDto) {
        // 1. 이메일로 유저 찾기
        User user = userRepository.findByEmail(loginDto.getEmail())
                .orElseThrow(() -> new RuntimeException("가입되지 않은 이메일입니다."));

        // 2. 비밀번호 일치 확인 (반드시 passwordEncoder.matches 사용!)
        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            throw new RuntimeException("비밀번호가 일치하지 않습니다.");
        }

        // 3. 토큰 생성
        String accessToken = jwtProvider.createAccessToken(user.getEmail(), user.getRole().getKey());
        String refreshToken = jwtProvider.createRefreshToken(user.getEmail());

        // 4. 리프레시 토큰은 Redis 등에 저장해두면 좋음 (이미 구현된 로직이 있다면 활용)

        return LoginResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    /**
     * 일반 회원가입
     */
    public Long signUp(UserSignUpDto signUpDto) {
        // 1. 이메일 중복 확인
        if (userRepository.findByEmail(signUpDto.getEmail()).isPresent()) {
            throw new RuntimeException("이미 가입된 이메일입니다.");
        }

        // 2. 이메일 인증 여부 확인 (Redis 마크 확인)
        if (!emailVerificationService.isVerified(signUpDto.getEmail())) {
            throw new RuntimeException("이메일 인증이 완료되지 않았습니다.");
        }

        // 3. 비밀번호 암호화 및 유저 객체 생성
        User user = User.builder()
                .name(signUpDto.getName())
                .email(signUpDto.getEmail())
                .password(passwordEncoder.encode(signUpDto.getPassword())) // 암호화해서 저장!
                .provider("local") // 일반 회원가입은 "local"
                .role(Role.USER)   // 기본 권한 USER
                .build();

        // 4. DB 저장
        return userRepository.save(user).getId();
    }
}
