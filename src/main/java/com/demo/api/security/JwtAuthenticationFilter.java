package com.demo.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                if (jwtTokenProvider.validateToken(token)) {
                    // 1) 토큰에서 필요한 정보 추출
                    Long userId = jwtTokenProvider.getUserId(token);
                    String email = jwtTokenProvider.getEmail(token);
                    String role = jwtTokenProvider.getRole(token);

                    // 2) 권한 구성 (ROLE_ 접두어 중복 방지)
                    String roleName = (role == null || role.isBlank())
                            ? null
                            : (role.startsWith("ROLE_") ? role : "ROLE_" + role); // (조건) ? (참일 때 실행) : (거짓일 때 실행)
                    List<SimpleGrantedAuthority> authorities =
                            (roleName == null) ? List.of() : List.of(new SimpleGrantedAuthority(roleName));
                    // Spring Security에서는 권한을 GrantedAuthority라는 객체로 관리. 단순히 문자열 "USER"로는 인식하지 않고,
                    // "ROLE_USER"처럼 "ROLE_" 접두어가 붙어야 "권한"으로 인식됨

                    // 3) 커스텀 principal
                    UserPrincipal principal = new UserPrincipal(userId, email, authorities);

                    // 4) 인증 토큰 구성 (Authentication 생성 시 principal로 UserPrincipal을 넣어야 함 (이메일x))
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(principal, null, authorities);
                    // UsernamePasswordAuthenticationToken : Spring Security에서 사용자 인증 정보를 담는 객체
                    // 이미 JwtTokenProvider에서 이미 검증을 끝냈으므로 비밀번호를 다시 인증 할 필요가 없기 때문에 null
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    // WebAuthenticationDetailsSource : Spring Security가 제공하는 유틸리티 클래스. 현재 HTTP요청 객체(HttpServletRequest)로부터
                    // 추가적인 디테일(부가정보 : IP주소, 세션 ID 등)을 뽑아서 WebAuthenticationDetails 객체를 만들어 줌

                    // 5) SecurityContext에 주입
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception ignored) {
            // 토큰이 잘못되었을 때 전체 요청이 500으로 죽지 않도록 방서
            // 필요한 경우 로깅 추가 가능 (예 : log.debug("Invalid JWT", ignored)
        }
        filterChain.doFilter(request, response);
        // 이 요청을 다음 필터(혹은 Controller)로 계속 전달
    }
}


