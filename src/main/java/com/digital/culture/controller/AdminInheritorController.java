package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Inheritor;
import com.digital.culture.service.InheritorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/inheritor")
public class AdminInheritorController {

    @Autowired
    private InheritorService inheritorService;

    // 后台：新增传承人（需管理员权限+参数校验）
    @PostMapping("/add")
    public Result<String> addInheritor(@Valid @RequestBody Inheritor inheritor) {
        return inheritorService.addInheritor(inheritor);
    }

    // 后台：删除传承人（需管理员权限）
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteInheritor(@PathVariable Long id) {
        return inheritorService.deleteInheritor(id);
    }

    // 获取所有传承人列表
    @GetMapping("/list")
    public Result<List<Inheritor>> getAllInheritors() {
        return inheritorService.getAllInheritors();
    }

    // 审核传承人资质
    @PutMapping("/audit")
    public Result<String> auditInheritor(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        return inheritorService.auditInheritor(id, status);
    }

    // 启用/禁用传承人
    @PutMapping("/status")
    public Result<String> updateInheritorStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        return inheritorService.updateInheritorStatus(id, status);
    }

    // 更新传承人头像
    @PutMapping("/avatar/{id}")
    public Result<String> updateInheritorAvatar(@PathVariable Long id, @RequestBody String avatarUrl) {
        return inheritorService.updateAvatar(id, avatarUrl);
    }

    // 更新传承人资料
    @PutMapping("/update")
    public Result<String> updateInheritor(@Valid @RequestBody Inheritor inheritor) {
        return inheritorService.updateInheritor(inheritor);
    }
}