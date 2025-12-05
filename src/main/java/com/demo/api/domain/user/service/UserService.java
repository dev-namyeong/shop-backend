package com.demo.api.domain.user.service;

import com.demo.api.domain.user.dto.request.LoginRequest;
import com.demo.api.domain.user.dto.request.SignupRequest;
import com.demo.api.domain.user.dto.response.LoginResponse;
import com.demo.api.domain.user.entity.User;
import com.demo.api.domain.user.repository.UserRepository;
import com.demo.api.global.PasswordPolicy;
import com.demo.api.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public void signup(SignupRequest req) {
        String email = req.email().trim().toLowerCase();
        String name = req.name() != null ? req.name().trim() : null;

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
        }

        // 비밀번호 정책: 유효하지 않으면 IllegalArgumentException 발생
        PasswordPolicy.validate(req.password());

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setName(req.name());
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("USER"); // 기본 롤 안전장치
        }

        userRepository.save(user);
    }

    public LoginResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("이메일 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BadCredentialsException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        String role = (user.getRole() == null || user.getRole().isBlank()) ? "USER" : user.getRole();
        String token = jwtTokenProvider.createToken(user.getId(), user.getEmail(), role);

        return new LoginResponse(token, user.getEmail(), user.getName());
    }
}






