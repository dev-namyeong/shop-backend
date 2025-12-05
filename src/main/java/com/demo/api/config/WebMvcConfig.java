package com.demo.api.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    // 업로드된 파일들이 실제로 저장될 서버 디렉토리 지정
    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // http://localhost:8081/uploads/파일명 으로 접근 가능
        registry.addResourceHandler("/uploads/**")
                // 클라이언트가 브라우저에서 /uploads/로 시작하는 URL로 요청할 때
                .addResourceLocations("file:" + uploadDir + "/");
                // 실제 서버의 디렉토리(uploadDir)에서 파일을 찾아서 응답으로 보냄
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // CorsRegistry: CORS정책을 등록하는 객체
        registry.addMapping("/**") // 모든 URL요청에 대해 CORS 허용
                .allowedOrigins("http://localhost:5173") // CORS를 허용할 출처를 지정(= 이 주소에서 오는 요청만 백엔드가 허용)
                .allowedMethods("GET","POST","PUT","PATCH","DELETE","OPTIONS") // 허용할 HTTP메서드 종류를 지정
                .allowedHeaders("*") // 요청에 포함될 수 있는 HTTP헤더 이름들을 지정
                .allowCredentials(true); // 브라우저가 인증정보(쿠키, 세션, Authorization 헤더)를 함께 전송할 수 있게 허용
    }
}
