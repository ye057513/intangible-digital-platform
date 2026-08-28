package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Material;
import com.digital.culture.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    // 查询所有材料（支持按 cultureId 筛选）
    @GetMapping("/list")
    public Result<List<Material>> getMaterialList(@RequestParam(required = false) Long cultureId) {
        if (cultureId != null) {
            return materialService.getMaterialsByCultureId(cultureId);
        }
        return materialService.getAllMaterials();
    }

    // 查询材料详情
    @GetMapping("/{id}")
    public Result<Material> getMaterialById(@PathVariable Long id) {
        return materialService.getMaterialById(id);
    }
}
