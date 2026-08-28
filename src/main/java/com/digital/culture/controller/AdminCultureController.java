package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.IntangibleCulture;
import com.digital.culture.service.IntangibleCultureService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/culture")
public class AdminCultureController {

    @Autowired
    private IntangibleCultureService cultureService;

    // 后台：查询所有非遗项目列表
    @GetMapping("/list")
    public Result<List<IntangibleCulture>> getAllCultures() {
        return cultureService.getAllCulture();
    }

    // 后台：新增非遗项目（需管理员权限）
    @PostMapping("/add")
    public Result<String> addCulture(@RequestBody IntangibleCulture culture, HttpServletRequest request) {
        // 从请求属性中获取创建人ID（拦截器已解析）
        Long creatorId = (Long) request.getAttribute("userId");
        // 管理员直接发布
        culture.setStatus(1);
        return cultureService.addCulture(culture, creatorId);
    }

    // 后台：修改非遗项目（需管理员权限）
    @PutMapping("/update")
    public Result<String> updateCulture(@RequestBody IntangibleCulture culture) {
        return cultureService.updateCulture(culture);
    }

    // 后台：审核非遗项目（需管理员权限）
    @PutMapping("/audit/{id}/{status}")
    public Result<String> auditCulture(@PathVariable Long id, @PathVariable Integer status) {
        return cultureService.auditCulture(id, status);
    }

    // 后台：删除非遗项目（需管理员权限）
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteCulture(@PathVariable Long id) {
        return cultureService.deleteCulture(id);
    }

    // 后台：更新项目封面（需管理员权限）
    @PutMapping("/cover/{id}")
    public Result<String> updateCover(@PathVariable Long id, @RequestBody String coverUrl) {
        return cultureService.updateCover(id, coverUrl);
    }

}
