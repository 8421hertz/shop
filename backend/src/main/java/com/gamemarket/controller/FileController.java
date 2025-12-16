package com.gamemarket.controller;

import com.gamemarket.common.BusinessException;
import com.gamemarket.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${file.upload-path:uploads}")
    private String uploadPath;

    @Value("${file.access-url:http://localhost:8080/api/file}")
    private String accessUrl;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    /**
     * 上传图片
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw BusinessException.of("请选择要上传的文件");
        }

        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw BusinessException.of("文件大小不能超过10MB");
        }

        // 获取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);

        // 检查文件类型
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw BusinessException.of("只支持上传图片文件（jpg、jpeg、png、gif、webp）");
        }

        // 按日期创建目录
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        
        // 将上传路径转换为绝对路径
        Path basePath = Paths.get(uploadPath).toAbsolutePath().normalize();
        Path dirPath = basePath.resolve(datePath);

        try {
            // 创建目录
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            // 生成新文件名
            String newFilename = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            Path filePath = dirPath.resolve(newFilename);

            // 保存文件（使用绝对路径）
            file.transferTo(filePath.toFile());

            // 返回访问URL
            String url = accessUrl + "/image/" + datePath + "/" + newFilename;
            log.info("文件上传成功: {}", url);

            return Result.success("上传成功", url);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw BusinessException.of("文件上传失败");
        }
    }

    /**
     * 批量上传图片
     */
    @PostMapping("/upload/batch")
    public Result<List<String>> uploadBatch(@RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length == 0) {
            throw BusinessException.of("请选择要上传的文件");
        }

        if (files.length > 9) {
            throw BusinessException.of("一次最多上传9张图片");
        }

        List<String> urls = Arrays.stream(files)
                .map(file -> upload(file).getData())
                .toList();

        return Result.success("上传成功", urls);
    }

    /**
     * 获取图片（静态资源访问）
     */
    @GetMapping("/image/{year}/{month}/{day}/{filename}")
    public void getImage(
            @PathVariable String year,
            @PathVariable String month,
            @PathVariable String day,
            @PathVariable String filename,
            jakarta.servlet.http.HttpServletResponse response) {
        
        String filePath = String.join(File.separator, uploadPath, year, month, day, filename);
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            response.setStatus(404);
            return;
        }

        try {
            String contentType = Files.probeContentType(path);
            response.setContentType(contentType != null ? contentType : "image/jpeg");
            Files.copy(path, response.getOutputStream());
        } catch (IOException e) {
            log.error("读取图片失败", e);
            response.setStatus(500);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}

