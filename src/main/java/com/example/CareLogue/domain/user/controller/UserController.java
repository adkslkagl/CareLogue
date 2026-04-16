package com.example.CareLogue.domain.user.controller;

import com.example.CareLogue.domain.user.dto.LoginRequestDto;
import com.example.CareLogue.domain.user.dto.LoginResponseDto;
import com.example.CareLogue.domain.user.dto.UserSignUpDto;

import com.example.CareLogue.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    /**
     * 일반 회원가입 요청 처리
     */
    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@RequestBody UserSignUpDto signUpDto) {
        userService.signUp(signUpDto);
        return ResponseEntity.ok("회원가입이 완료되었습니다. 로그인을 진행해주세요.");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginDto) {
        return ResponseEntity.ok(userService.login(loginDto));
    }

    // UserController.java

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("✅ 축하합니다! 토큰 인증에 성공하여 컨트롤러까지 도달했습니다!");
    }
}