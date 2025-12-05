package com.demo.api.cart.controller;

import com.demo.api.cart.dto.CartItemRequest;
import com.demo.api.cart.dto.CartResponse;
import com.demo.api.cart.service.CartService;
import com.demo.api.global.ApiResponse;
import com.demo.api.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartApiController {

    private final CartService cartService;

    /**
     * 장바구니 담기
     * POST /api/cart/items  { productId, quantity }
     */
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<Void>> addItem(@RequestBody CartItemRequest req,
                                                     @AuthenticationPrincipal UserPrincipal p) {
        cartService.addItem(p.getUserId(), req.getProductId(), req.getQuantity());
        return ResponseEntity.ok(ApiResponse.ok());
    }

    /**
     * 장바구니 조회
     * GET /api/cart
     */
    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(@AuthenticationPrincipal UserPrincipal p) {
        CartResponse cart = cartService.getCart(p.getUserId());
        return ResponseEntity.ok(ApiResponse.ok(cart));
    }

    /**
     * 수량 변경
     * PATCH /api/cart/items/{cartItemId}  { quantity }
     */
    @PatchMapping("/items/{cartItemId}")
    public ResponseEntity<ApiResponse<Void>> updateQty(@PathVariable Long cartItemId,
                                                       @RequestBody CartItemRequest req,
                                                       @AuthenticationPrincipal UserPrincipal p) {
        cartService.updateQty(p.getUserId(), cartItemId, req.getQuantity());
        return ResponseEntity.ok(ApiResponse.ok());
    }

    /**
     * 항목 삭제
     * DELETE /api/cart/items/{cartItemId}
     */
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<ApiResponse<Void>> removeItem(@PathVariable Long cartItemId,
                                                        @AuthenticationPrincipal UserPrincipal p) {
        cartService.removeItem(p.getUserId(), cartItemId);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    /**
     * 장바구니 비우기
     * DELETE /api/cart/clear
     */
    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<Void>> clear(@AuthenticationPrincipal UserPrincipal p) {
        cartService.clear(p.getUserId());
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
