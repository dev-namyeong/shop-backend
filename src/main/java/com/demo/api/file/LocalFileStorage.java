package com.demo.api.file;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Component
public class LocalFileStorage {

    private final Path root;

    public LocalFileStorage(@Value("${file.upload-dir}") String dir) throws IOException {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(this.root);
    }

    public String save(MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("빈 파일은 업로드할 수 없습니다.");
        String original = file.getOriginalFilename();
        String ext = (original != null && original.contains(".")) ? original.substring(original.lastIndexOf(".")) : "";
        String filename = UUID.randomUUID() + ext;
        Path target = this.root.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        // 정적 핸들러 매핑 기준으로 URL 반환
        return "/uploads/" + filename;
    }

    public void deleteByUrl(String url) throws IOException {
        // url이 /uploads/xxx 형태라고 가정
        String name = url.replaceFirst("^/uploads/", "");
        Path p = this.root.resolve(name);
        if (Files.exists(p)) Files.delete(p);
    }
}
