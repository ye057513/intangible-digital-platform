package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.IntangibleCulture;
import com.digital.culture.entity.Video;
import com.digital.culture.service.IntangibleCultureService;
import com.digital.culture.service.VideoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Autowired
    private IntangibleCultureService cultureService;

    @Autowired
    private VideoService videoService;

    // 获取个性化推荐内容（非遗项目）
    @GetMapping("/list")
    public Result<List<IntangibleCulture>> getRecommendations(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return cultureService.getRecommendations(userId);
    }

    // 获取个性化推荐内容（包含视频）
    @GetMapping("/all")
    public Result<Map<String, Object>> getRecommendationsWithVideos(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return cultureService.getRecommendationsWithVideos(userId);
    }

    // 获取热门视频推荐
    @GetMapping("/videos")
    public Result<List<Video>> getVideoRecommendations(HttpServletRequest request) {
        return videoService.getAllApprovedVideos();
    }
}
