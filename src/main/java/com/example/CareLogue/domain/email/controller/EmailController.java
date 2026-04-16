package com.example.CareLogue.domain.email.controller;

import com.example.CareLogue.domain.email.dto.EmailCheckDto;
import com.example.CareLogue.domain.email.dto.EmailRequestDto;
import com.example.CareLogue.domain.email.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/email")
public class EmailController {

    private final EmailVerificationService emailVerificationService;

    // 1. 인증번호 발송 API
    @PostMapping("/send")
    public ResponseEntity<String> sendEmailPath(@RequestBody EmailRequestDto requestDto) {
        emailVerificationService.sendVerificationCode(requestDto.getEmail());
        return ResponseEntity.ok("인증번호가 발송되었습니다.");
    }

    // 2. 인증번호 확인 API
    @PostMapping("/verify")
    public ResponseEntity<String> verifyCode(@RequestBody EmailCheckDto checkDto) {
        boolean isVerified = emailVerificationService.verifyCode(checkDto.getEmail(), checkDto.getCode());

        if (isVerified) {
            return ResponseEntity.ok("인증에 성공하였습니다.");
        } else {
            return ResponseEntity.status(400).body("인증번호가 일치하지 않거나 만료되었습니다.");
        }
    }
}