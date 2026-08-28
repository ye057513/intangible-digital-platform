package com.digital.culture.service.impl;

import com.digital.culture.entity.Comment;
import com.digital.culture.entity.Inheritor;
import com.digital.culture.entity.IntangibleCulture;
import com.digital.culture.entity.User;
import com.digital.culture.entity.Video;
import com.digital.culture.mapper.CommentLikeMapper;
import com.digital.culture.mapper.CommentMapper;
import com.digital.culture.mapper.InheritorMapper;
import com.digital.culture.mapper.IntangibleCultureMapper;
import com.digital.culture.mapper.UserMapper;
import com.digital.culture.mapper.VideoMapper;
import com.digital.culture.service.CommentService;
import com.digital.culture.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IntangibleCultureMapper cultureMapper;

    @Autowired
    private InheritorMapper inheritorMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public Comment createComment(Long userId, String targetType, Long targetId, String content, Long parentId) {
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setTargetType(targetType);
        comment.setTargetId(targetId);
        comment.setContent(content);
        comment.setParentId(parentId);
        comment.setLikes(0);
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.insert(comment);

        // 发送通知
        sendCommentNotification(userId, targetType, targetId, content, parentId);

        return comment;
    }

    private void sendCommentNotification(Long userId, String targetType, Long targetId, String content, Long parentId) {
        try {
            User commentUser = userMapper.selectById(userId);
            String username = commentUser != null ? commentUser.getUsername() : "匿名用户";
            String targetName = getTargetName(targetType, targetId);

            if (parentId != null) {
                // 回复评论 -> 通知原评论作者
                Comment parentComment = commentMapper.selectById(parentId);
                if (parentComment != null && !parentComment.getUserId().equals(userId)) {
                    String shortContent = content.length() > 30 ? content.substring(0, 30) + "..." : content;
                    notificationService.createNotification(
                        parentComment.getUserId(),
                        "收到新回复",
                        username + " 回复了您的评论：" + shortContent,
                        "REPLY",
                        parentId
                    );
                }
            } else {
                // 新评论 -> 通知内容作者（如果是传承人页面）
                if ("inheritor".equals(targetType)) {
                    Inheritor inheritor = inheritorMapper.selectById(targetId);
                    if (inheritor != null && inheritor.getUserId() != null && !inheritor.getUserId().equals(userId)) {
                        String shortContent = content.length() > 30 ? content.substring(0, 30) + "..." : content;
                        notificationService.createNotification(
                            inheritor.getUserId(),
                            "收到新评论",
                            username + " 评论了您的传承人主页：" + shortContent,
                            "COMMENT",
                            targetId
                        );
                    }
                }
            }
        } catch (Exception e) {
            // 通知发送失败不影响主流程
            System.err.println("发送评论通知失败: " + e.getMessage());
        }
    }

    private String getTargetName(String targetType, Long targetId) {
        try {
            switch (targetType) {
                case "culture":
                    IntangibleCulture culture = cultureMapper.selectById(targetId);
                    return culture != null ? culture.getName() : "未知项目";
                case "inheritor":
                    Inheritor inheritor = inheritorMapper.selectById(targetId);
                    return inheritor != null ? inheritor.getName() : "未知传承人";
                case "video":
                    Video video = videoMapper.selectById(targetId);
                    return video != null ? video.getTitle() : "未知视频";
                default:
                    return "未知内容";
            }
        } catch (Exception e) {
            return "未知内容";
        }
    }

    @Override
    public List<Map<String, Object>> getCommentsByTarget(String targetType, Long targetId, Long currentUserId) {
        List<Map<String, Object>> comments = commentMapper.selectByTargetWithUser(targetType, targetId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Map<String, Object> comment : comments) {
            Map<String, Object> item = buildCommentVOFromMap(comment, currentUserId);

            // 获取该评论的回复列表
            Long commentId = ((Number) comment.get("id")).longValue();
            List<Map<String, Object>> replies = commentMapper.selectByParentIdWithUser(commentId);
            List<Map<String, Object>> replyList = new ArrayList<>();
            for (Map<String, Object> reply : replies) {
                replyList.add(buildCommentVOFromMap(reply, currentUserId));
            }
            item.put("replies", replyList);
            item.put("replyCount", replyList.size());

            result.add(item);
        }
        return result;
    }

    private Map<String, Object> buildCommentVOFromMap(Map<String, Object> comment, Long currentUserId) {
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", comment.get("id"));
        vo.put("userId", comment.get("userId"));
        vo.put("targetType", comment.get("targetType"));
        vo.put("targetId", comment.get("targetId"));
        vo.put("content", comment.get("content"));
        vo.put("parentId", comment.get("parentId"));
        vo.put("likes", comment.get("likes"));
        vo.put("status", comment.get("status"));
        vo.put("createTime", comment.get("createTime"));
        vo.put("updateTime", comment.get("updateTime"));

        // 直接从Map中获取用户名（SQL JOIN已查询）
        String username = (String) comment.get("username");
        vo.put("username", username != null ? username : "匿名用户");
        vo.put("avatar", comment.get("avatar"));

        // 查询当前用户是否已点赞
        boolean liked = false;
        if (currentUserId != null) {
            Long cid = ((Number) comment.get("id")).longValue();
            liked = commentLikeMapper.existsByCommentAndUser(cid, currentUserId);
        }
        vo.put("isLiked", liked);

        return vo;
    }

    @Override
    public List<Comment> getReplies(Long parentId) {
        // 手动查询回复列表并转换为Comment对象
        List<Map<String, Object>> replyMaps = commentMapper.selectByParentIdWithUser(parentId);
        List<Comment> replies = new ArrayList<>();
        for (Map<String, Object> map : replyMaps) {
            Comment c = new Comment();
            c.setId(((Number) map.get("id")).longValue());
            c.setUserId(((Number) map.get("userId")).longValue());
            c.setTargetType((String) map.get("targetType"));
            c.setTargetId(((Number) map.get("targetId")).longValue());
            c.setContent((String) map.get("content"));
            if (map.get("parentId") != null) {
                c.setParentId(((Number) map.get("parentId")).longValue());
            }
            c.setLikes((Integer) map.get("likes"));
            c.setStatus((Integer) map.get("status"));
            replies.add(c);
        }
        return replies;
    }

    @Override
    public Integer getCommentCount(String targetType, Long targetId) {
        return commentMapper.countByTarget(targetType, targetId);
    }

    @Override
    public Map<String, Object> toggleLike(Long commentId, Long userId) {
        Map<String, Object> result = new HashMap<>();
        boolean exists = commentLikeMapper.existsByCommentAndUser(commentId, userId);

        if (exists) {
            // 已点赞 -> 取消点赞
            commentLikeMapper.deleteLike(commentId, userId);
            commentMapper.decrementLikes(commentId);
            result.put("liked", false);
        } else {
            // 未点赞 -> 点赞
            commentLikeMapper.insertLike(commentId, userId);
            commentMapper.incrementLikes(commentId);
            result.put("liked", true);

            // 发送点赞通知（异步，不影响主流程）
            sendLikeNotification(commentId, userId);
        }

        // 返回最新点赞数
        Comment comment = commentMapper.selectById(commentId);
        result.put("likes", comment != null ? comment.getLikes() : 0);
        return result;
    }

    private void sendLikeNotification(Long commentId, Long userId) {
        try {
            Comment comment = commentMapper.selectById(commentId);
            if (comment != null && !comment.getUserId().equals(userId)) {
                User likeUser = userMapper.selectById(userId);
                String username = likeUser != null ? likeUser.getUsername() : "匿名用户";
                String shortContent = comment.getContent().length() > 20 ?
                    comment.getContent().substring(0, 20) + "..." : comment.getContent();
                notificationService.createNotification(
                    comment.getUserId(),
                    "收到新点赞",
                    username + " 点赞了您的评论：" + shortContent,
                    "LIKE",
                    commentId
                );
            }
        } catch (Exception e) {
            System.err.println("发送点赞通知失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteComment(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment != null) {
            comment.setStatus(0);
            comment.setUpdateTime(LocalDateTime.now());
            commentMapper.updateById(comment);
        }
    }

    @Override
    public List<Comment> getCommentsByUserId(Long userId, Integer limit) {
        return commentMapper.selectByUserId(userId, limit);
    }

    @Override
    public List<Map<String, Object>> getCommentsByUserId(Long userId) {
        // 查询当前用户的所有评论
        List<Comment> comments = commentMapper.selectByUserId(userId, 1000);

        // 按目标类型和目标ID分组
        Map<String, Map<String, Object>> groups = new LinkedHashMap<>();

        for (Comment comment : comments) {
            String targetType = comment.getTargetType();
            Long targetId = comment.getTargetId();
            String groupKey = targetType + "_" + targetId;

            if (!groups.containsKey(groupKey)) {
                Map<String, Object> group = new HashMap<>();
                group.put("targetType", targetType);
                group.put("targetId", targetId);
                group.put("groupName", getGroupName(targetType, targetId));
                group.put("comments", new ArrayList<Map<String, Object>>());
                groups.put(groupKey, group);
            }

            Map<String, Object> commentMap = new HashMap<>();
            commentMap.put("id", comment.getId());
            commentMap.put("content", comment.getContent());
            commentMap.put("likes", comment.getLikes());
            commentMap.put("createTime", comment.getCreateTime());
            commentMap.put("parentId", comment.getParentId());

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> commentList = (List<Map<String, Object>>) groups.get(groupKey).get("comments");
            commentList.add(commentMap);
        }

        return new ArrayList<>(groups.values());
    }

    private String getGroupName(String targetType, Long targetId) {
        try {
            switch (targetType) {
                case "culture":
                    IntangibleCulture culture = cultureMapper.selectById(targetId);
                    return culture != null ? culture.getName() : "未知项目";
                case "inheritor":
                    Inheritor inheritor = inheritorMapper.selectById(targetId);
                    return inheritor != null ? "传承人：" + inheritor.getName() : "未知传承人";
                case "video":
                    Video video = videoMapper.selectById(targetId);
                    return video != null ? "视频：" + video.getTitle() : "未知视频";
                default:
                    return "未知内容";
            }
        } catch (Exception e) {
            return "未知内容";
        }
    }

    @Override
    public List<Map<String, Object>> getAllCommentsForAdmin(String targetType, Long targetId, String keyword) {
        // 查询所有评论（包括已删除的，用于管理），直接关联用户表获取用户名
        List<Map<String, Object>> commentMaps;
        if (targetType != null && targetId != null) {
            // 按目标查询时，使用JOIN查询获取用户名
            commentMaps = commentMapper.selectByTargetWithUser(targetType, targetId);
        } else if (keyword != null && !keyword.isEmpty()) {
            commentMaps = commentMapper.selectByKeywordWithUser(keyword);
        } else {
            commentMaps = commentMapper.selectAllCommentsWithUser();
        }

        // 按目标类型分组
        Map<Long, Map<String, Object>> cultureGroups = new LinkedHashMap<>();
        Map<Long, Map<String, Object>> inheritorGroups = new LinkedHashMap<>();
        Map<Long, Map<String, Object>> videoGroups = new LinkedHashMap<>();
        Map<String, Map<String, Object>> otherGroups = new LinkedHashMap<>();

        for (Map<String, Object> item : commentMaps) {
            String itemTargetType = (String) item.get("targetType");
            Long itemTargetId = item.get("targetId") != null ? Long.valueOf(item.get("targetId").toString()) : null;
            Long itemParentId = item.get("parentId") != null ? Long.valueOf(item.get("parentId").toString()) : null;

            // 管理员额外信息
            item.put("isReply", itemParentId != null);
            if (itemParentId != null) {
                Comment parent = commentMapper.selectById(itemParentId);
                item.put("parentContent", parent != null ? parent.getContent() : "原评论已删除");
            }

            if ("culture".equals(itemTargetType)) {
                Long cultureId = itemTargetId;
                if (!cultureGroups.containsKey(cultureId)) {
                    IntangibleCulture culture = cultureMapper.selectById(cultureId);
                    Map<String, Object> group = new HashMap<>();
                    group.put("cultureId", cultureId);
                    group.put("cultureName", culture != null ? culture.getName() : "未知项目");
                    group.put("comments", new ArrayList<Map<String, Object>>());
                    cultureGroups.put(cultureId, group);
                }
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> commentList = (List<Map<String, Object>>) cultureGroups.get(cultureId).get("comments");
                commentList.add(item);
            } else if ("inheritor".equals(itemTargetType)) {
                Long inheritorId = itemTargetId;
                if (!inheritorGroups.containsKey(inheritorId)) {
                    Inheritor inheritor = inheritorMapper.selectById(inheritorId);
                    Map<String, Object> group = new HashMap<>();
                    group.put("cultureId", inheritorId);
                    group.put("cultureName", inheritor != null ? "传承人：" + inheritor.getName() : "未知传承人");
                    group.put("comments", new ArrayList<Map<String, Object>>());
                    inheritorGroups.put(inheritorId, group);
                }
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> commentList = (List<Map<String, Object>>) inheritorGroups.get(inheritorId).get("comments");
                commentList.add(item);
            } else if ("video".equals(itemTargetType)) {
                Long videoId = itemTargetId;
                if (!videoGroups.containsKey(videoId)) {
                    Video video = videoMapper.selectById(videoId);
                    Map<String, Object> group = new HashMap<>();
                    group.put("cultureId", videoId);
                    group.put("cultureName", video != null ? "视频：" + video.getTitle() : "未知视频");
                    group.put("comments", new ArrayList<Map<String, Object>>());
                    videoGroups.put(videoId, group);
                }
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> commentList = (List<Map<String, Object>>) videoGroups.get(videoId).get("comments");
                commentList.add(item);
            } else {
                // 其他类型（视频等）单独分组
                String typeStr = itemTargetType != null ? itemTargetType : "unknown";
                Long commentTargetId = itemTargetId != null ? itemTargetId : 0L;
                String groupKey = typeStr + "_" + commentTargetId;
                if (!otherGroups.containsKey(groupKey)) {
                    Map<String, Object> group = new HashMap<>();
                    group.put("targetType", typeStr);
                    group.put("targetId", commentTargetId);
                    String groupName = getTargetTypeName(itemTargetType);
                    if (commentTargetId > 0) {
                        groupName = groupName + " " + commentTargetId;
                    }
                    group.put("groupName", groupName);
                    group.put("comments", new ArrayList<Map<String, Object>>());
                    otherGroups.put(groupKey, group);
                }
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> commentList = (List<Map<String, Object>>) otherGroups.get(groupKey).get("comments");
                commentList.add(item);
            }
        }

        // 合并结果：先显示非遗项目分组，再显示传承人分组，再显示视频分组，最后显示其他
        List<Map<String, Object>> result = new ArrayList<>();
        result.addAll(cultureGroups.values());
        result.addAll(inheritorGroups.values());
        result.addAll(videoGroups.values());
        result.addAll(otherGroups.values());
        return result;
    }

    private String getTargetTypeName(String type) {
        if (type == null) return "未知类型";
        switch (type) {
            case "culture": return "非遗项目";
            case "inheritor": return "非遗传承人";
            case "video": return "视频";
            case "news": return "资讯";
            default: return type;
        }
    }
}
