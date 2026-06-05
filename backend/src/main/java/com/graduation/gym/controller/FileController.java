package com.graduation.gym.controller;

import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.config.FileStorageProperties;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/files")
public class FileController {
    private final FileStorageProperties fileStorageProperties;

    public FileController(FileStorageProperties fileStorageProperties) {
        this.fileStorageProperties = fileStorageProperties;
    }

    @RoleRequired({"ADMIN", "MEMBER"})
    @PostMapping("/upload")
    public ApiResponse<Map<String, String>> upload(@RequestParam("file") MultipartFile file,
                                                   @RequestParam("module") String module) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        if (!StringUtils.hasText(module)) {
            throw new IllegalArgumentException("上传模块不能为空");
        }
        long maxSize = "avatar".equals(module) ? 2 * 1024 * 1024 : 5 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小超出限制");
        }
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/jpeg")
                || contentType.equals("image/png")
                || contentType.equals("image/jpg")
                || contentType.equals("image/webp"))) {
            throw new IllegalArgumentException("仅支持 jpg、jpeg、png、webp 图片格式");
        }

        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        File folder = new File(fileStorageProperties.getUploadDir(), module + File.separator + datePath);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IllegalStateException("创建上传目录失败");
        }

        String originalName = file.getOriginalFilename();
        String suffix = "";
        if (StringUtils.hasText(originalName) && originalName.contains(".")) {
            suffix = originalName.substring(originalName.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + suffix;
        File target = new File(folder, filename);
        file.transferTo(target);

        String relativePath = "/uploads/" + module + "/" + datePath + "/" + filename;
        Map<String, String> result = new HashMap<String, String>();
        result.put("url", relativePath.replace("\\", "/"));
        result.put("filename", filename);
        return ApiResponse.ok(result);
    }
}
