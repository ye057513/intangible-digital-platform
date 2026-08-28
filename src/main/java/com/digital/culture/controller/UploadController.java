package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {
    // 使用项目内部路径存储上传文件
    private static final String UPLOAD_PATH = System.getProperty("user.dir") + "/upload/";
    private static final String AVATAR_PATH = UPLOAD_PATH + "avatar/";
    private static final String COVER_PATH = UPLOAD_PATH + "cover/";
    private static final String VIDEO_PATH = UPLOAD_PATH + "video/";

    // 上传视频文件
    @PostMapping("/video")
    public Result<String> uploadVideo(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            return Result.fail("文件格式错误");
        }
        String suffix = originalName.substring(originalName.lastIndexOf("."));
        if (!suffix.matches(".*\\.(mp4|webm|ogg|avi|mov)$")) {
            return Result.fail("只支持mp4、webm、ogg、avi、mov格式的视频");
        }
        File dir = new File(VIDEO_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
            dir.setWritable(true, false);
            dir.setReadable(true, false);
        }
        String fileName = "video_" + UUID.randomUUID().toString() + suffix;
        try {
            File destFile = new File(VIDEO_PATH + fileName);
            file.transferTo(destFile);
            destFile.setReadable(true, false);
            String fileUrl = "http://localhost:8081/upload/video/" + fileName;
            return Result.success(fileUrl);
        } catch (Exception e) {
            return Result.fail("上传失败：" + e.getMessage());
        }
    }

    // 上传文件（图片/视频，需管理员权限）
    @PostMapping("/file")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file) {
        // 1. 校验文件是否为空
        if (file.isEmpty()) {
            return Result.fail("文件不能为空");
        }
        // 2. 创建上传目录
        File dir = new File(UPLOAD_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 3. 生成唯一文件名（避免重复）
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            return Result.fail("文件格式错误");
        }
        String suffix = originalName.substring(originalName.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + suffix;
        // 4. 保存文件
        try {
            file.transferTo(new File(UPLOAD_PATH + fileName));
            // 返回文件访问URL（前端可直接访问）
            String fileUrl = "http://localhost:8081/upload/" + fileName;
            return Result.success(fileUrl);
        } catch (Exception e) {
            return Result.fail("上传失败：" + e.getMessage());
        }
    }

    // 上传头像（公开接口）
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        // 1. 校验文件是否为空
        if (file.isEmpty()) {
            return Result.fail("文件不能为空");
        }
        // 2. 校验文件类型（只允许图片）
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            return Result.fail("文件格式错误");
        }
        String suffix = originalName.substring(originalName.lastIndexOf("."));
        if (!suffix.matches(".*\\.(jpg|jpeg|png|gif|webp)$")) {
            return Result.fail("只支持jpg、jpeg、png、gif、webp格式的图片");
        }
        // 3. 创建头像目录
        File dir = new File(AVATAR_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 4. 生成唯一文件名
        String fileName = "avatar_" + UUID.randomUUID().toString() + suffix;
        // 5. 保存文件
        try {
            file.transferTo(new File(AVATAR_PATH + fileName));
            // 返回文件访问URL
            String fileUrl = "http://localhost:8081/upload/avatar/" + fileName;
            return Result.success(fileUrl);
        } catch (Exception e) {
            return Result.fail("上传失败：" + e.getMessage());
        }
    }

    // 上传项目封面（公开接口）
    @PostMapping("/cover")
    public Result<String> uploadCover(@RequestParam("file") MultipartFile file) {
        // 1. 校验文件是否为空
        if (file.isEmpty()) {
            return Result.fail("文件不能为空");
        }
        // 2. 校验文件类型（只允许图片）
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            return Result.fail("文件格式错误");
        }
        String suffix = originalName.substring(originalName.lastIndexOf("."));
        if (!suffix.matches(".*\\.(jpg|jpeg|png|gif|webp)$")) {
            return Result.fail("只支持jpg、jpeg、png、gif、webp格式的图片");
        }
        // 3. 创建封面目录
        File dir = new File(COVER_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 4. 生成唯一文件名
        String fileName = "cover_" + UUID.randomUUID().toString() + suffix;
        // 5. 保存文件
        try {
            file.transferTo(new File(COVER_PATH + fileName));
            // 返回文件访问URL
            String fileUrl = "http://localhost:8081/upload/cover/" + fileName;
            return Result.success(fileUrl);
        } catch (Exception e) {
            return Result.fail("上传失败：" + e.getMessage());
        }
    }
}