package com.example.CareLogue.global.auth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @GetMapping("/loginSuccess")
    public String loginSuccess(
            @RequestParam String accessToken,
            @RequestParam String refreshToken,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String uniqueId) { // 👈 고유 ID 받을 준비!

        return "<h1>🎉 구글 로그인 완벽 성공! 🎉</h1>" +
                "<b>접속한 이메일:</b> " + email + "<br><br>" +
                "<b>구글 고유 ID:</b> " + uniqueId + "<br><br>" + // 👈 화면에 출력!
                "<b>Access Token:</b> " + accessToken + "<br><br>" +
                "<b>Refresh Token:</b> " + refreshToken;
    }
}