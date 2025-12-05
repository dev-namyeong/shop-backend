package com.demo.api.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

// SecurityContext에 넣어 줄 로그인 사용자 정보
@Getter
@AllArgsConstructor
public class UserPrincipal {
    private final Long userId;
    private final String email;
    private final Collection<? extends GrantedAuthority> authorities;
}
