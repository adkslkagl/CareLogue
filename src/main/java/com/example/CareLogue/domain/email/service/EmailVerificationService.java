package com.example.CareLogue.domain.email.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final JavaMailSender mailSender;
    private final StringRedisTemplate redisTemplate;

    private static final String AUTH_PREFIX = "EMAIL_AUTH:";
    private static final String DONE_PREFIX = "DONE:"; // 인증 완료 마크 접두사
    private static final long TIME_LIMIT = 5 * 60L;

    /**
     * 1. 인증번호 생성 및 메일 발송
     */
    public void sendVerificationCode(String email) {
        String code = createCode();

        redisTemplate.opsForValue().set(
                AUTH_PREFIX + email,
                code,
                TIME_LIMIT,
                TimeUnit.SECONDS
        );

        sendEmail(email, code);
        log.info("인증번호 발송 완료: {} -> {}", email, code);
    }

    /**
     * 2. 인증번호 검증 (여기서 인증 완료 마크까지 남깁니다)
     */
    public boolean verifyCode(String email, String code) {
        String savedCode = redisTemplate.opsForValue().get(AUTH_PREFIX + email);

        if (savedCode == null) {
            log.warn("인증 시간이 만료되었거나 이메일이 잘못됨: {}", email);
            return false;
        }

        if (savedCode.equals(code)) {
            // 인증 성공 시 기존 번호 삭제
            redisTemplate.delete(AUTH_PREFIX + email);
            // 🚀 핵심: 회원가입 시 확인할 "인증 완료 증표"를 Redis에 5분간 저장
            redisTemplate.opsForValue().set(DONE_PREFIX + email, "TRUE", 5, TimeUnit.MINUTES);

            log.info("이메일 인증 성공 및 마크 생성: {}", email);
            return true;
        }

        log.warn("인증번호 불일치: 입력={}, 실제={}", code, savedCode);
        return false;
    }

    /**
     * 3. 회원가입 전 인증 여부 최종 확인
     */
    public boolean isVerified(String email) {
        return "TRUE".equals(redisTemplate.opsForValue().get(DONE_PREFIX + email));
    }

    private String createCode() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    private void sendEmail(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("bongpro1227@gmail.com");
        message.setTo(toEmail);
        message.setSubject("[CareLogue] 회원가입 인증번호 안내");
        message.setText("안녕하세요. CareLogue입니다.\n\n" +
                "회원가입을 위한 인증번호는 다음과 같습니다.\n" +
                "인증번호: [" + code + "]\n\n" +
                "5분 이내에 입력해 주세요. 감사합니다.");

        mailSender.send(message);
    }
}