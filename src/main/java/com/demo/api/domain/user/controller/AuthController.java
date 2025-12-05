package com.demo.api.domain.user.controller;

import com.demo.api.domain.user.dto.request.LoginRequest;
import com.demo.api.domain.user.dto.request.SignupRequest;
import com.demo.api.domain.user.dto.response.LoginResponse;
import com.demo.api.domain.user.service.UserService;
import com.demo.api.global.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Void>> signup(@RequestBody @Valid SignupRequest req) {
        userService.signup(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok());
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody @Valid LoginRequest req) {
        LoginResponse res = userService.login(req);
        return ResponseEntity.ok(ApiResponse.ok(res));
    }
}
