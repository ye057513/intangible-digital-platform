package com.digital.culture.service.impl;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.IntangibleCulture;
import com.digital.culture.entity.UserTag;
import com.digital.culture.entity.Video;
import com.digital.culture.mapper.IntangibleCultureMapper;
import com.digital.culture.mapper.LearningRecordMapper;
import com.digital.culture.mapper.UserTagMapper;
import com.digital.culture.mapper.VideoMapper;
import com.digital.culture.service.IntangibleCultureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class IntangibleCultureServiceImpl implements IntangibleCultureService {

    @Autowired
    private IntangibleCultureMapper cultureMapper;

    @Autowired
    private LearningRecordMapper learningRecordMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private UserTagMapper userTagMapper;

    @Override
    public Result<String> addCulture(IntangibleCulture culture, Long creatorId) {
        if (culture.getName() == null || culture.getName().isEmpty()) {
            return Result.fail("非遗名称不能为空");
        }
        culture.setCreatorId(creatorId);
        int rows = cultureMapper.insert(culture);
        return rows > 0 ? Result.success("新增非遗项目成功") : Result.fail("新增失败");
    }

    @Override
    public Result<List<IntangibleCulture>> getAllCulture() {
        List<IntangibleCulture> list = cultureMapper.selectAll();
        return Result.success(list);
    }

    @Override
    public Result<IntangibleCulture> getCultureById(Long id) {
        IntangibleCulture culture = cultureMapper.selectById(id);
        if (culture == null) {
            return Result.fail("非遗项目不存在");
        }
        return Result.success(culture);
    }

    @Override
    public Result<String> updateCulture(IntangibleCulture culture) {
        if (culture.getId() == null) {
            return Result.fail("非遗ID不能为空");
        }
        int rows = cultureMapper.update(culture);
        return rows > 0 ? Result.success("修改非遗项目成功") : Result.fail("修改失败");
    }

    @Override
    public Result<String> deleteCulture(Long id) {
        int rows = cultureMapper.deleteById(id);
        return rows > 0 ? Result.success("删除非遗项目成功") : Result.fail("删除失败");
    }

    @Override
    public Result<String> auditCulture(Long id, Integer status) {
        IntangibleCulture culture = cultureMapper.selectById(id);
        if (culture == null)
            return Result.fail("非遗项目不存在");

        // 状态值：0-待审核，1-已发布，2-已下架
        if (status == null || status < 0 || status > 2) {
            return Result.fail("无效的审核状态值");
        }

        culture.setStatus(status);
        int rows = cultureMapper.update(culture);
        return rows > 0 ? Result.success("审核操作成功") : Result.fail("审核操作失败");
    }

    @Override
    public Result<List<IntangibleCulture>> getRecommendations(Long userId) {
        // 如果用户未登录，返回热门非遗项目
        if (userId == null) {
            return Result.success(cultureMapper.selectHotCulture());
        }

        // 1. 获取用户标签
        List<UserTag> userTags = userTagMapper.selectByUserId(userId);
        boolean hasTags = userTags != null && !userTags.isEmpty();

        List<IntangibleCulture> recommendations = new ArrayList<>();

        // 2. 如果有用户标签，优先根据标签推荐
        if (hasTags) {
            List<String> tagNames = userTags.stream()
                .map(UserTag::getTag)
                .collect(Collectors.toList());

            // 根据标签匹配非遗项目名称、类型、描述
            List<IntangibleCulture> allCultures = cultureMapper.selectAll();
            Map<IntangibleCulture, Integer> matchScores = new HashMap<>();

            for (IntangibleCulture culture : allCultures) {
                int score = 0;
                String name = culture.getName() != null ? culture.getName() : "";
                String type = culture.getType() != null ? culture.getType() : "";
                String description = culture.getDescription() != null ? culture.getDescription() : "";

                for (String tag : tagNames) {
                    String lowerTag = tag.toLowerCase();
                    if (name.toLowerCase().contains(lowerTag)) score += 3;
                    if (type.toLowerCase().contains(lowerTag)) score += 2;
                    if (description.toLowerCase().contains(lowerTag)) score += 1;
                }

                if (score > 0) {
                    matchScores.put(culture, score);
                }
            }

            // 按匹配分数排序，分数高的优先
            recommendations = matchScores.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .map(Map.Entry::getKey)
                .limit(10)
                .collect(Collectors.toList());
        }

        // 3. 如果推荐列表不足 5 个，补充热门项目
        if (recommendations.size() < 5) {
            List<IntangibleCulture> hotCultures = cultureMapper.selectHotCulture();
            for (IntangibleCulture item : hotCultures) {
                if (recommendations.stream().noneMatch(r -> r.getId().equals(item.getId()))) {
                    recommendations.add(item);
                }
                if (recommendations.size() >= 10)
                    break;
            }
        }

        return Result.success(recommendations);
    }

    @Override
    public Result<Map<String, Object>> getRecommendationsWithVideos(Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取非遗项目推荐（基于用户标签）
        List<IntangibleCulture> cultureRecommendations = new ArrayList<>();
        if (userId != null) {
            List<UserTag> userTags = userTagMapper.selectByUserId(userId);
            if (userTags != null && !userTags.isEmpty()) {
                List<String> tagNames = userTags.stream().map(UserTag::getTag).collect(Collectors.toList());
                List<IntangibleCulture> allCultures = cultureMapper.selectAll();
                Map<IntangibleCulture, Integer> matchScores = new HashMap<>();
                for (IntangibleCulture culture : allCultures) {
                    int score = 0;
                    String name = culture.getName() != null ? culture.getName() : "";
                    String type = culture.getType() != null ? culture.getType() : "";
                    String description = culture.getDescription() != null ? culture.getDescription() : "";
                    for (String tag : tagNames) {
                        String lowerTag = tag.toLowerCase();
                        if (name.toLowerCase().contains(lowerTag)) score += 3;
                        if (type.toLowerCase().contains(lowerTag)) score += 2;
                        if (description.toLowerCase().contains(lowerTag)) score += 1;
                    }
                    if (score > 0) matchScores.put(culture, score);
                }
                cultureRecommendations = matchScores.entrySet().stream()
                    .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                    .map(Map.Entry::getKey).limit(8).collect(Collectors.toList());
            }
        }
        // 补充热门项目
        if (cultureRecommendations.size() < 5) {
            List<IntangibleCulture> hotCultures = cultureMapper.selectHotCulture();
            for (IntangibleCulture item : hotCultures) {
                if (cultureRecommendations.stream().noneMatch(r -> r.getId().equals(item.getId()))) {
                    cultureRecommendations.add(item);
                }
                if (cultureRecommendations.size() >= 8) break;
            }
        }
        
        // 获取视频推荐（热门视频）
        List<Video> videoRecommendations = videoMapper.selectHotVideos();
        
        result.put("cultures", cultureRecommendations);
        result.put("videos", videoRecommendations);
        return Result.success(result);
    }

    @Override
    public Result<List<IntangibleCulture>> getCultureByType(String type) {
        List<IntangibleCulture> list = cultureMapper.selectByType(type);
        return Result.success(list);
    }

    @Override
    public Result<List<IntangibleCulture>> searchCulture(String keyword) {
        List<IntangibleCulture> list = cultureMapper.searchByName(keyword);
        return Result.success(list);
    }

    @Override
    public Result<List<IntangibleCulture>> getCultureByTag(String tag) {
        List<IntangibleCulture> list = cultureMapper.selectByTag(tag);
        return Result.success(list);
    }

    @Override
    public Result<String> updateCover(Long id, String coverUrl) {
        if (id == null || coverUrl == null || coverUrl.isEmpty()) {
            return Result.fail("项目ID和封面URL不能为空");
        }
        int rows = cultureMapper.updateCover(id, coverUrl);
        return rows > 0 ? Result.success("封面更新成功") : Result.fail("封面更新失败");
    }
}