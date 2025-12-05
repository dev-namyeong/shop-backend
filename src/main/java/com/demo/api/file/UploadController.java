package com.demo.api.file;

import com.demo.api.global.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/uploads")
public class UploadController {

    private final LocalFileStorage storage;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UploadResponse> upload(@RequestPart("file") MultipartFile file) throws Exception {
        // 간단한 이미지 타입 점검(선택)
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("이미지 파일만 업로드 가능합니다.");
        }
        String url = storage.save(file); // ex) /uploads/uuid.jpg
        return ApiResponse.ok(new UploadResponse(url));
    }

    public record UploadResponse(String url) {}
}
