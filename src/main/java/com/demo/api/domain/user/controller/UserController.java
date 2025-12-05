package com.demo.api.domain.user.controller;

import com.demo.api.domain.user.dto.response.UserMeResponse;
import com.demo.api.domain.user.repository.UserRepository;
import com.demo.api.global.ApiResponse;
import com.demo.api.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserMeResponse>> me(@RequestHeader("Authorization") String auth) {
        String token = (auth != null && auth.startsWith("Bearer ")) ? auth.substring(7) : null;
        Long userId = jwtTokenProvider.getUserId(token);
        var u = userRepository.findById(userId).orElseThrow();

        String role = u.getRole();
        if (role != null && role.startsWith("ROLE_")) {
            role = role.substring(5); // ✅ ROLE_ 접두사 제거
        }

        // ✅ 여기서 role 변수 사용해야 함
        return ResponseEntity.ok(ApiResponse.ok(
                new UserMeResponse(u.getId(), u.getEmail(), u.getName(), role)
        ));
    }
}
