package com.itheima.controller;

import com.itheima.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${app.upload-path}")
    private String uploadPath;

    /**
     * 上传文件（图片）
     * POST /api/upload/image
     * 返回访问路径
     */
    @PostMapping("/image")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return Result.fail("文件为空");

        // 生成唯一文件名
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String newName = UUID.randomUUID().toString().substring(0, 8) + "_"
                       + System.currentTimeMillis() + ext;

        // 按日期分目录
        String dateDir = LocalDate.now().toString();
        File dir = new File(uploadPath + dateDir);
        if (!dir.exists()) dir.mkdirs();

        // 保存文件
        try {
            Path filePath = Paths.get(dir.getAbsolutePath(), newName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            return Result.fail("上传失败: " + e.getMessage());
        }

        // 返回访问 URL
        String url = "/uploads/" + dateDir + "/" + newName;
        Map<String, String> data = new HashMap<>();
        data.put("url", url);
        return Result.ok("上传成功", data);
    }
}
