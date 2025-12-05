package com.demo.api.config;

import com.demo.api.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity // Spring Security 활성화
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
// Spring Security의 전체 동작 방식을 설정하는 클래스
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    // 시큐리티 필터 체인의 구성을 코드로 정의. 반환되는 체인이 실제 보안 동작을 결정
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http

                // CORS & CSRF & 세션
                .cors(Customizer.withDefaults())
                // http.cors() : 스프링 시큐리티의 CORS 지원 기능을 킴
                // Customizer.withDefaults() : "기본 설정(= CorsConfigurationSource 빈)을 써라"
                .csrf(csrf -> csrf.disable())
                // CSRF : 로그인된 사용자의 세션을 악용해, 사용자가 의도하지 않은 요청을 보내는 공격
                // 현 프로젝트는 JWT 기반 인증이기 때문에 CSRF 토큰을 검증 할 필요가 없음
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // .sessionManagement() : 세션 정책 관련 설정 시작
                // .sessionCreationPolicy() : 세션을 어떻게 다룰지 지정
                // SessionCreationPolicy.STATELESS : 세션을 만들지도, 사용하지도 않겠다.(Spring Security는 요청마다 독립적으로 JWT만 검증하고 끝냄)

                // 401/403 응답 형식 지정 (리다이렉트 방지)
                .exceptionHandling(ex -> ex
                        // 인증/인가 실패 시 동작을 커스터마이징. 기본 폼 로그인/리다이렉트 대신 JSON응답으로 통일
                        .authenticationEntryPoint((req, res, e) -> {
                            res.setStatus(401);
                            res.setContentType("application/json;charset=UTF-8");
                            res.getWriter().write(
                                    "{\"success\":false,\"message\":\"인증이 필요합니다.\",\"code\":\"AUTH_401\"}"
                            );
                        })
                        // "인증 자체가 없는" 요청(통큰 없음/형식 이상/ 만료 등)일 때의 응답 포맷
                        .accessDeniedHandler((req, res, e) -> {
                            res.setStatus(403);
                            res.setContentType("application/json;charset=UTF-8");
                            res.getWriter().write(
                                    "{\"success\":false,\"message\":\"접근 권한이 없습니다.\",\"code\":\"AUTH_403\"}"
                            );
                        })
                )

                // 요청 경로/메서드별 접근 권한(인가) 규칙 정의 시작
                .authorizeHttpRequests(auth -> auth
                        // CORS 프리플라이트(OPTIONS)는 컨트롤러 가기 전에 통과되어야 하므로 전부 허용
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // 공개 엔드포인트(회원가입/로그인, 헬스체크, 루트 페이지 등 누구나 접근 가능한 공개 API)
                        .requestMatchers(HttpMethod.POST, "/api/auth/signup", "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/health", "/health", "/").permitAll()

                        // (선택) 상품/카테고리 조회 공개라면 여기도 허용
                        .requestMatchers(HttpMethod.GET, "/api/products/**", "/api/categories/**").permitAll()

                        // 관리자만 허용
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // 나머지는 인증 필요
                        .anyRequest().authenticated()
            )

            // UsernamePasswordAuthenticationFilter 실행 이전에 JWT 필터를 삽입
            // (폼 로그인 필터가 동작하기 전에 헤더의 토큰을 검증해서 SecurityContext에 인증객체를 세팅해야 함)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
