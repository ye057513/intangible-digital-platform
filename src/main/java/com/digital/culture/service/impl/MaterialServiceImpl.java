package com.digital.culture.service.impl;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Material;
import com.digital.culture.mapper.MaterialMapper;
import com.digital.culture.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MaterialServiceImpl implements MaterialService {

    @Autowired
    private MaterialMapper materialMapper;

    @Override
    public Result<String> addMaterial(Material material) {
        if (material.getName() == null || material.getName().trim().isEmpty()) {
            return Result.fail("材料名称不能为空");
        }
        int rows = materialMapper.insert(material);
        return rows > 0 ? Result.success("新增材料成功") : Result.fail("新增失败");
    }

    @Override
    public Result<String> updateMaterial(Material material) {
        if (material.getId() == null) {
            return Result.fail("材料ID不能为空");
        }
        int rows = materialMapper.update(material);
        return rows > 0 ? Result.success("更新材料成功") : Result.fail("更新失败");
    }

    @Override
    public Result<String> deleteMaterial(Long id) {
        int rows = materialMapper.deleteById(id);
        return rows > 0 ? Result.success("删除材料成功") : Result.fail("删除失败");
    }

    @Override
    public Result<Material> getMaterialById(Long id) {
        Material material = materialMapper.selectById(id);
        if (material == null) {
            return Result.fail("材料不存在");
        }
        return Result.success(material);
    }

    @Override
    public Result<List<Material>> getMaterialsByCultureId(Long cultureId) {
        List<Material> list = materialMapper.selectByCultureId(cultureId);
        return Result.success(list);
    }

    @Override
    public Result<List<Material>> getAllMaterials() {
        List<Material> list = materialMapper.selectAll();
        return Result.success(list);
    }

    @Override
    public Result<List<Material>> getMaterialsByUploaderId(Long uploaderId) {
        if (uploaderId == null) {
            return Result.fail("上传者ID不能为空");
        }
        List<Material> list = materialMapper.selectByUploaderId(uploaderId);
        return Result.success(list);
    }

    @Override
    public Result<String> updateImage(Long id, String imageUrl) {
        if (id == null || imageUrl == null || imageUrl.isEmpty()) {
            return Result.fail("材料ID和图片URL不能为空");
        }
        int rows = materialMapper.updateImage(id, imageUrl);
        return rows > 0 ? Result.success("图片更新成功") : Result.fail("图片更新失败");
    }
}
