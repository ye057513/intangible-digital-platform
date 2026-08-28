package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Material;
import com.digital.culture.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/material")
public class AdminMaterialController {

    @Autowired
    private MaterialService materialService;

    @PostMapping("/add")
    public Result<String> addMaterial(@RequestBody Material material) {
        return materialService.addMaterial(material);
    }

    @PutMapping("/update")
    public Result<String> updateMaterial(@RequestBody Material material) {
        return materialService.updateMaterial(material);
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteMaterial(@PathVariable Long id) {
        return materialService.deleteMaterial(id);
    }

    // 更新材料图片
    @PutMapping("/image/{id}")
    public Result<String> updateMaterialImage(@PathVariable Long id, @RequestBody String imageUrl) {
        return materialService.updateImage(id, imageUrl);
    }
}
