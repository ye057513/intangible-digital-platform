package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Favorite;
import com.digital.culture.entity.Inheritor;
import com.digital.culture.entity.IntangibleCulture;
import com.digital.culture.entity.Video;
import com.digital.culture.mapper.FavoriteMapper;
import com.digital.culture.mapper.InheritorMapper;
import com.digital.culture.mapper.IntangibleCultureMapper;
import com.digital.culture.mapper.VideoMapper;
import com.digital.culture.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private IntangibleCultureMapper cultureMapper;

    @Autowired
    private InheritorMapper inheritorMapper;

    @Autowired
    private VideoMapper videoMapper;

    public static final int TYPE_CULTURE = 1;
    public static final int TYPE_INHERITOR = 2;
    public static final int TYPE_VIDEO = 3;
    public static final int TYPE_MATERIAL = 4;

    @Transactional
    public Result<String> toggleFavorite(Long userId, Integer type, Long targetId) {
        Favorite existing = favoriteMapper.findByUserAndTarget(userId, type, targetId);

        if (existing != null) {
            favoriteMapper.deleteByUserAndTarget(userId, type, targetId);
            return Result.success("取消收藏成功");
        } else {
            Favorite favorite = new Favorite(userId, type, targetId);
            favoriteMapper.insert(favorite);
            // 发送收藏通知
            sendFavoriteNotification(userId, type, targetId);
            return Result.success("收藏成功");
        }
    }

    private void sendFavoriteNotification(Long userId, Integer type, Long targetId) {
        try {
            String targetName = getTargetName(type, targetId);
            String typeName = getTypeName(type);
            switch (type) {
                case TYPE_INHERITOR:
                    Inheritor inheritor = inheritorMapper.selectById(targetId);
                    if (inheritor != null && inheritor.getUserId() != null && !inheritor.getUserId().equals(userId)) {
                        notificationService.createNotification(
                            inheritor.getUserId(),
                            "收到新收藏",
                            "有用户收藏了您的传承人主页：" + targetName,
                            "FAVORITE",
                            targetId
                        );
                    }
                    break;
                case TYPE_CULTURE:
                case TYPE_VIDEO:
                    // 可以扩展通知给内容发布者
                    break;
            }
        } catch (Exception e) {
            System.err.println("发送收藏通知失败: " + e.getMessage());
        }
    }

    private String getTargetName(Integer type, Long targetId) {
        try {
            switch (type) {
                case TYPE_CULTURE:
                    IntangibleCulture culture = cultureMapper.selectById(targetId);
                    return culture != null ? culture.getName() : "未知项目";
                case TYPE_INHERITOR:
                    Inheritor inheritor = inheritorMapper.selectById(targetId);
                    return inheritor != null ? inheritor.getName() : "未知传承人";
                case TYPE_VIDEO:
                    Video video = videoMapper.selectById(targetId);
                    return video != null ? video.getTitle() : "未知视频";
                default:
                    return "未知内容";
            }
        } catch (Exception e) {
            return "未知内容";
        }
    }

    private String getTypeName(Integer type) {
        switch (type) {
            case TYPE_CULTURE: return "非遗项目";
            case TYPE_INHERITOR: return "传承人";
            case TYPE_VIDEO: return "视频";
            case TYPE_MATERIAL: return "材料";
            default: return "内容";
        }
    }

    public Result<Boolean> isFavorite(Long userId, Integer type, Long targetId) {
        Favorite favorite = favoriteMapper.findByUserAndTarget(userId, type, targetId);
        return Result.success(favorite != null);
    }

    public Result<List<Long>> getFavoriteIds(Long userId, Integer type) {
        List<Long> ids = favoriteMapper.findTargetIdsByUserAndType(userId, type);
        return Result.success(ids);
    }

    public Result<Integer> getFavoriteCount(Long userId, Integer type) {
        int count = favoriteMapper.countByUserAndType(userId, type);
        return Result.success(count);
    }
}
