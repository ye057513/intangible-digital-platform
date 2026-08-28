package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping("/check")
    public Result<Boolean> checkFavorite(@RequestParam Long userId, @RequestParam Integer type,
            @RequestParam Long targetId) {
        return favoriteService.isFavorite(userId, type, targetId);
    }

    @PostMapping("/toggle")
    public Result<String> toggleFavorite(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        Integer type = Integer.valueOf(params.get("type").toString());
        Long targetId = Long.valueOf(params.get("targetId").toString());
        return favoriteService.toggleFavorite(userId, type, targetId);
    }

    @GetMapping("/list")
    public Result<List<Long>> getFavoriteList(@RequestParam Long userId, @RequestParam Integer type) {
        return favoriteService.getFavoriteIds(userId, type);
    }

    @GetMapping("/count")
    public Result<Integer> getFavoriteCount(@RequestParam Long userId, @RequestParam Integer type) {
        return favoriteService.getFavoriteCount(userId, type);
    }
}
