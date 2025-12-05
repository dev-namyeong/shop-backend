package com.demo.api.domain.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 255)
    private String email;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(length = 50)
    private String name;

    @Column(nullable = false, length = 30)
    private String role = "USER";

    @PrePersist // 엔티티가 처음 DB에 저장되기 전에 자동 실행
    @PreUpdate // 엔티티가 수정되어 DB에 반영되기 전에 자동 실행
    private void normalize() {
        // 데이터를 "정상화(normalize)"하는 메서드 : 저장하기 전에 형식을 깔끔하게 정리(clean up)하는 역할
        if (email != null) {
            email = email.trim().toLowerCase();
            // 이메일 문자열을 정리하는 코드
            // trim() : 문자열 양쪽 끝의 공백(스페이스, 탭, 줄바꿈 등)을 제거
            // toLowerCase() : 모든 문자를 소문자로 변환
        }
        if (role == null || role.isBlank()) {
            role = "USER";
        }
    }
}
