package com.demo.api.config;

import com.demo.api.domain.user.entity.User;
import com.demo.api.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 서버 시작 시 관리자 계정을 자동으로 1회 생성하는 설정 클래스
 */
@Configuration
@RequiredArgsConstructor
public class UserInitConfig {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initAdminUser() {
        return args -> {
            if (!userRepository.existsByEmail("admin@example.com")) {
                User admin = new User();
                admin.setEmail("admin@example.com");
                admin.setName("관리자");
                admin.setPassword(passwordEncoder.encode("admin123")); // 기본 비밀번호
                admin.setRole("ADMIN");
                userRepository.save(admin);
                System.out.println("✅ 관리자 계정 생성됨: admin@example.com / admin123");
            } else {
                System.out.println("ℹ️ 관리자 계정이 이미 존재합니다. (admin@example.com)");
            }
        };
    }
}
