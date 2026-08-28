package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Material;
import java.util.List;

public interface MaterialService {
    Result<String> addMaterial(Material material);

    Result<String> updateMaterial(Material material);

    Result<String> deleteMaterial(Long id);

    Result<Material> getMaterialById(Long id);

    Result<List<Material>> getMaterialsByCultureId(Long cultureId);

    Result<List<Material>> getAllMaterials();

    Result<List<Material>> getMaterialsByUploaderId(Long uploaderId);

    Result<String> updateImage(Long id, String imageUrl); // 更新材料图片
}
