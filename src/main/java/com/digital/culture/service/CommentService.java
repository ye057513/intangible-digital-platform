package com.digital.culture.service;

import com.digital.culture.entity.Comment;

import java.util.List;
import java.util.Map;

public interface CommentService {

    Comment createComment(Long userId, String targetType, Long targetId, String content, Long parentId);

    List<Map<String, Object>> getCommentsByTarget(String targetType, Long targetId, Long currentUserId);

    List<Comment> getReplies(Long parentId);

    Integer getCommentCount(String targetType, Long targetId);

    Map<String, Object> toggleLike(Long commentId, Long userId);

    void deleteComment(Long commentId);

    List<Comment> getCommentsByUserId(Long userId, Integer limit);

    List<Map<String, Object>> getCommentsByUserId(Long userId);

    // ========== 管理员方法 ==========

    List<Map<String, Object>> getAllCommentsForAdmin(String targetType, Long targetId, String keyword);
}
