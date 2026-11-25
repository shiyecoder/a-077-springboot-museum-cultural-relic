package com.museum.controller;

import com.museum.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${file.upload.path}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result<List<String>> uploadFiles(@RequestParam(value = "files", required = false) MultipartFile[] files,
                                             @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            // 创建上传目录
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            List<String> fileUrls = new ArrayList<>();
            
            // 处理单个文件上传
            if (file != null && !file.isEmpty()) {
                String url = saveFile(file);
                if (url != null) {
                    fileUrls.add(url);
                }
            }
            
            // 处理多个文件上传
            if (files != null) {
                for (MultipartFile f : files) {
                    if (f.isEmpty()) {
                        continue;
                    }
                    String url = saveFile(f);
                    if (url != null) {
                        fileUrls.add(url);
                    }
                }
            }

            if (fileUrls.isEmpty()) {
                return Result.error("没有上传任何文件");
            }

            return Result.success("上传成功", fileUrls);
        } catch (Exception e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    private String saveFile(MultipartFile file) throws IOException {
        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            return null;
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        if (!isImageFile(extension)) {
            throw new RuntimeException("不支持的文件类型，仅支持图片文件");
        }

        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString() + extension;
        String filePath = uploadPath + fileName;

        // 保存文件
        file.transferTo(new File(filePath));

        // 返回文件URL（不需要包含context-path，因为前端会自动处理）
        return "/uploads/" + fileName;
    }

    @DeleteMapping("/delete")
    public Result<Void> deleteFile(@RequestParam String fileUrl) {
        try {
            // 从URL中提取文件名
            String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            String filePath = uploadPath + fileName;

            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
                return Result.success("删除成功");
            } else {
                return Result.error("文件不存在");
            }
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    private boolean isImageFile(String extension) {
        String[] allowedExtensions = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"};
        for (String allowed : allowedExtensions) {
            if (extension.equalsIgnoreCase(allowed)) {
                return true;
            }
        }
        return false;
    }
}

