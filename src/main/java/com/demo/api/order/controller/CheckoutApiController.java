package com.demo.api.order.controller;


import com.demo.api.global.ApiResponse;
import com.demo.api.order.dto.CheckoutSummaryDto;
import com.demo.api.order.service.CheckoutService;
import com.demo.api.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/checkout")
// 결제 페이지(Checkout)에 들어가기 전에, 현재 로그인한 사용자의 장바구니 정보를 불러오는 API
public class CheckoutApiController {

    private final CheckoutService checkoutService;

    @GetMapping
    public ResponseEntity<ApiResponse<CheckoutSummaryDto>> summary(@AuthenticationPrincipal UserPrincipal p) {
        CheckoutSummaryDto result = checkoutService.precheck(p.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}

// JWT토큰 : 사용자가 로그인할 때 서버가 발급해주는 증명서
// Authentication 객체 : 서버가 토큰을 검증한 뒤, 사용자 정보를 꺼내 Spring Security 내부에서 사용하기 편하게 만든 객체
