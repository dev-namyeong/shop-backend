package com.demo.api.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String secret; // application.yml에 설정된 비밀키

    private Key key;
    private final long validityInMilliseconds = 1000L * 60 * 60; // 1시간 유효

    @PostConstruct
    // JWT를 서명(sign)하거나 검증(verify)할 때 사용할 Key 객체를 만드는 메서드
    void init() {
        // secret 문자열로 HS256용 HMAC 키 생성
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // 토큰 생성 (토큰 구조 : header.payload.signature)
    public String createToken(Long userId, String email, String role) {
        long now = System.currentTimeMillis();
        Date expiry = new Date(now + validityInMilliseconds);

        return Jwts.builder()
                .setSubject(email) // payload, 이메일을 토큰의 주체(Subject)로 지정
                .setIssuedAt(new Date(now)) // payload
                .setExpiration(expiry) // payload
                .claim("userId", userId) // payload
                .claim("email", email) // payload
                .claim("role", role) // payload
                .setIssuer("shop-api") // payload, 이 토큰을 누가 만들었나 표시(대규모 시스템에서 권장)
                .signWith(key,SignatureAlgorithm.HS256) // header + signature 생성
                .compact(); // 최종 JWT 생성
    } // header는 .signWith(key,SignatureAlgorithm.HS256) 에서 생성 ({ "alg"(서명알고리즘) : "HS256", "typ"(토큰 타입) : "JWT" })

    // 서명/만료 등 유효성 검사
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder() // JWT를 읽고 검증하는 객체를 만드는 빌더
                    .setSigningKey(key) // 검증에 사용할 비밀키를 설정
                    .setAllowedClockSkewSeconds(30) // 서버 시간 오차 허용
                    .build() // parser 완성
                    .parseClaimsJws(token);
                    // 실제로 전달받은 토큰 분석
                    // 클라이언트가 보낸 JWT(header.payload.signature)를 받아서 서버가 가진 key로 "signature"를 직접 다시 계산해보고, 둘이 같은지 비교
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 공통: Claims(payload 부분) 추출 헬퍼
    // Claims : JWT의 payload(데이터 덩어리)를 자바 객체(Map 형태)로 표현
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody(); // parseClaimsJws()의 결과 중에서 "body"(payload 부분 = Claims)를 꺼냄
    }

    // userId 추출
    public Long getUserId(String token) {
        Object v = getClaims(token).get("userId");
        return (v != null) ? Long.valueOf(v.toString()) : null;
    }

    // email 추출
    public String getEmail(String token) {
        Object email = getClaims(token).get("email");
        return email != null ? email.toString() : null;
    }

    // role 추출
    public String getRole(String token) {
        Object role = getClaims(token).get("role");
        return role != null ? role.toString() : null;
    }

}
