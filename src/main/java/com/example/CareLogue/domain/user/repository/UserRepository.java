package com.example.CareLogue.domain.user.repository;

import com.example.CareLogue.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 소셜 로그인으로 반환되는 값 중 email을 통해
     * 이미 생성된 사용자인지(기존 회원), 처음 가입하는 사용자인지(신규 회원) 판단하기 위한 메서드입니다.
     */
    Optional<User> findByEmail(String email);
}
