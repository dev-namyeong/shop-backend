package com.demo.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration // 스프링에게 이 클래스 안에 Bean 설정이 있다고 알림
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource(){
        // CORS 규칙의 소스를 만들어 반환하는 메서드. 스프링 시큐리티가 참조
        CorsConfiguration cfg = new CorsConfiguration();
        // CORS 규칙을 담은 빈 그릇(cfg) 생성

        cfg.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://localhost:3000"

        ));

        cfg.setAllowCredentials(true);

        // 허용할 http메서드
        cfg.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        // 클라이언트가 요청에 실어 보낼 수 있는 헤더 지정
        cfg.setAllowedHeaders(List.of("Authorization","Content-Type","X-Requested-With"));
        // 응답 헤더를 브라우저가 어디까지 읽을 수 있게 허용할지 지정
        cfg.setExposedHeaders(List.of("Authorization","Location"));

        // 프리플라이트 요청을 캐시할 시간 설정
        // 프리플라이트 : 특정한 HTTP요청을 보낼 때 요청을 보내기 전에 서버가 요청을 받아도 되는지 미리 확인 하는 요청
        cfg.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // UrlBasedCorsConfigurationSource는 URL(요청 경로)별로 CORS 정책을 다르게 설정 할 수 있게 도와주는 클래스
        source.registerCorsConfiguration("/**", cfg);
        // registerCorsConfiguration(패턴, 설정) : 특정 URL패턴에 CORS 설정(cfg)을 등록
        return source;
        // source 객체를 리턴해서, 메서드(corsConfigurationSource()) 전체가 하나의 Bean으로 등록됨

    }
}
