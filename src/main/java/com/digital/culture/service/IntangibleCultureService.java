package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.IntangibleCulture;
import java.util.List;
import java.util.Map;

public interface IntangibleCultureService {
    Result<String> addCulture(IntangibleCulture culture, Long creatorId); // 新增非遗项目

    Result<List<IntangibleCulture>> getAllCulture(); // 查询所有非遗项目

    Result<IntangibleCulture> getCultureById(Long id); // 根据ID查询

    Result<String> updateCulture(IntangibleCulture culture); // 修改非遗项目

    Result<String> deleteCulture(Long id); // 删除非遗项目

    Result<String> auditCulture(Long id, Integer status); // 审核非遗项目

    Result<List<IntangibleCulture>> getRecommendations(Long userId); // 获取个性化推荐内容

    Result<Map<String, Object>> getRecommendationsWithVideos(Long userId); // 获取个性化推荐（包含视频）

    Result<List<IntangibleCulture>> getCultureByType(String type); // 按类型查询

    Result<List<IntangibleCulture>> searchCulture(String keyword); // 关键词搜索

    Result<List<IntangibleCulture>> getCultureByTag(String tag); // 按标签查询

    Result<String> updateCover(Long id, String coverUrl); // 更新项目封面
}