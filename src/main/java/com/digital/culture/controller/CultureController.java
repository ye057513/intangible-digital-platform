package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Inheritor;
import com.digital.culture.entity.IntangibleCulture;
import com.digital.culture.service.InheritorService;
import com.digital.culture.service.IntangibleCultureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/culture")
public class CultureController {

    @Autowired
    private IntangibleCultureService cultureService;

    @Autowired
    private InheritorService inheritorService;

    // 前台：查询所有非遗项目（支持按类型筛选和名称搜索）
    @GetMapping("/list")
    public Result<List<IntangibleCulture>> getAllCulture(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword) {
        if (type != null && !type.isEmpty()) {
            return cultureService.getCultureByType(type);
        }
        if (keyword != null && !keyword.isEmpty()) {
            return cultureService.searchCulture(keyword);
        }
        return cultureService.getAllCulture();
    }

    // 前台：根据ID查询非遗项目详情
    @GetMapping("/{id}")
    public Result<IntangibleCulture> getCultureById(@PathVariable Long id) {
        return cultureService.getCultureById(id);
    }

    // 前台：按标签查询非遗项目
    @GetMapping("/tag/{tag}")
    public Result<List<IntangibleCulture>> getCultureByTag(@PathVariable String tag) {
        return cultureService.getCultureByTag(tag);
    }

    // 前台：查询非遗项目的传承人
    @GetMapping("/{id}/inheritors")
    public Result<List<Inheritor>> getInheritorsByCultureId(@PathVariable Long id) {
        return inheritorService.getInheritorByCultureId(id);
    }
}