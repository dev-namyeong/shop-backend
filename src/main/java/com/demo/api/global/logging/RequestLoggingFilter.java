package com.demo.api.global.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@Order(1)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String auth = Optional.ofNullable(req.getHeader("Authorization")).map(h -> "Y").orElse("N");
        log.info("[REQ] {} {} Auth={}", req.getMethod(), req.getRequestURI(), auth);
        try {
            chain.doFilter(req, res);
        } finally {
            log.info("[RES] {} {} -> {}", req.getMethod(), req.getRequestURI(), res.getStatus());
        }
    }
}