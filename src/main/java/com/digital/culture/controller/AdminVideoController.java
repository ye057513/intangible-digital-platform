package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Video;
import com.digital.culture.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/video")
public class AdminVideoController {

    @Autowired
    private VideoService videoService;

    // 视频列表（全部，含待审核）
    @GetMapping("/list")
    public Result<List<Video>> getAllVideos() {
        return videoService.getAllVideos();
    }

    // 添加视频（管理员直接发布）
    @PostMapping("/add")
    public Result<String> addVideo(@RequestBody Video video, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        video.setPublisherId(userId);
        video.setStatus(1);
        return videoService.publishVideo(video);
    }

    // 更新视频
    @PutMapping("/update")
    public Result<String> updateVideo(@RequestBody Video video) {
        return videoService.updateVideo(video);
    }

    // 审核视频（通过/拒绝/下架）
    @PutMapping("/audit")
    public Result<String> auditVideo(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        Long auditorId = (Long) request.getAttribute("userId");
        return videoService.auditVideo(id, status, auditorId);
    }

    // 删除视频
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteVideo(@PathVariable Long id) {
        return videoService.deleteVideo(id);
    }
}
