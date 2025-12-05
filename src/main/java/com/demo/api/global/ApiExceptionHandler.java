package com.demo.api.global;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.Optional;

@RestControllerAdvice
public class ApiExceptionHandler {

    /* ====================== 공통 유틸 ====================== */
    private HttpHeaders errorHeaders(HttpServletRequest req, Exception ex) {
        HttpHeaders h = new HttpHeaders();
        if (req != null) h.add("X-Error-Path", req.getRequestURI());
        if (ex != null)  h.add("X-Error-Type", ex.getClass().getSimpleName());
        return h;
    }

    /** 제약 위반 메시지 가공: 제약 이름/원인 메시지에서 사용자 친화적 메시지로 치환 */
    private String resolveConstraintMessage(DataIntegrityViolationException ex) {
        // 가장 구체적인 원인 메시지 추출(드라이버별로 다름)
        String raw = Optional.ofNullable(ex.getMostSpecificCause())
                .map(Throwable::getMessage)
                .orElseGet(ex::getMessage);
        if (raw == null) return "데이터 제약을 위반했습니다.";

        String lower = raw.toLowerCase();

        // 자주 쓰는 제약 키워드별 매핑 (필요시 추가)
        if (lower.contains("uk_user_email") || lower.contains("unique") && lower.contains("email")) {
            return "이미 존재하는 이메일입니다.";
        }
        if (lower.contains("uk_product_name") || (lower.contains("unique") && lower.contains("product") && lower.contains("name"))) {
            return "이미 존재하는 상품명입니다.";
        }
        if (lower.contains("fk_") && lower.contains("product")) {
            return "다른 데이터가 이 상품을 참조하고 있어 삭제할 수 없습니다.";
        }

        // 데이터베이스별 흔한 패턴
        if (lower.contains("unique constraint") || lower.contains("duplicate entry")) {
            return "이미 존재하는 값입니다.";
        }
        if (lower.contains("foreign key")) {
            return "참조 중인 데이터가 있어 처리할 수 없습니다.";
        }

        // 기본 메시지
        return "데이터 제약을 위반했습니다.";
    }

    /* ====================== 인증/인가 ====================== */

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuth(AuthenticationException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .headers(errorHeaders(req, ex))
                .body(ApiResponse.fail("인증이 필요합니다.", "AUTH_401"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .headers(errorHeaders(req, ex))
                .body(ApiResponse.fail("접근 권한이 없습니다.", "AUTH_403"));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .headers(errorHeaders(req, ex))
                .body(ApiResponse.fail("이메일 또는 비밀번호가 올바르지 않습니다.", "LOGIN_BAD_CREDENTIALS"));
    }

    /* ====================== 도메인/비즈니스 ====================== */

    // 존재하지 않는 리소스 → 404
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleEntityNotFound(EntityNotFoundException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .headers(errorHeaders(req, ex))
                .body(ApiResponse.fail(ex.getMessage(), "NOT_FOUND"));
    }

    // 비즈니스 충돌/유효성 위반 등 → 409
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .headers(errorHeaders(req, ex))
                .body(ApiResponse.fail(ex.getMessage(), "BUSINESS_CONFLICT"));
    }

    // @Valid 바인딩 에러 → 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + " " + err.getDefaultMessage())
                .orElse("요청 값이 올바르지 않습니다.");
        return ResponseEntity.badRequest()
                .headers(errorHeaders(req, ex))
                .body(ApiResponse.fail(msg, "VALIDATION_ERROR"));
    }

    // DB 제약 위반 (Unique/Foreign Key 등) → 409 (메시지 정교화)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest req) {
        String msg = resolveConstraintMessage(ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .headers(errorHeaders(req, ex))
                .body(ApiResponse.fail(msg, "DB_CONSTRAINT"));
    }

    // 낙관적 락 충돌 → 409
    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ApiResponse<Void>> handleOptimisticLock(Exception ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .headers(errorHeaders(req, ex))
                .body(ApiResponse.fail(
                        "다른 사용자가 이미 상품을 수정했습니다. 새로고침 후 다시 시도해주세요.",
                        "OPTIMISTIC_LOCK_CONFLICT"
                ));
    }

    /* ====================== 기타 예외 ====================== */

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .headers(errorHeaders(req, ex))
                .body(ApiResponse.fail("서버 오류가 발생했습니다.", "INTERNAL_ERROR"));
    }
}
