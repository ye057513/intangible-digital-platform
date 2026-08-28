package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Video;
import com.digital.culture.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class VideoController {

    @Autowired
    private VideoService videoService;

    // 查询所有已审核通过的视频
    @GetMapping("/video/list")
    public Result<List<Video>> getAllApprovedVideos() {
        return videoService.getAllApprovedVideos();
    }

    // 查看视频详情
    @GetMapping("/video/{id}")
    public Result<Video> getVideoById(@PathVariable Long id) {
        return videoService.getVideoById(id);
    }

    // 查询非遗项目下的视频列表（仅已审核通过的）
    @GetMapping("/culture/{id}/videos")
    public Result<List<Video>> getVideosByCultureId(@PathVariable Long id) {
        return videoService.getVideosByCultureId(id);
    }
}
