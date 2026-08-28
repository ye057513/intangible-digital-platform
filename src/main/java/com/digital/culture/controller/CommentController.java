package com.digital.culture.controller;

import com.digital.culture.entity.Comment;
import com.digital.culture.entity.User;
import com.digital.culture.service.CommentService;
import com.digital.culture.service.UserService;
import com.digital.culture.common.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserService userService;

    @PostMapping("/add")
    public Result<Comment> addComment(HttpServletRequest request,
                                      @RequestBody Map<String, Object> params) {
        String targetType = (String) params.get("targetType");
        Long targetId = params.get("targetId") != null ? Long.parseLong(params.get("targetId").toString()) : null;
        String content = (String) params.get("content");
        Long parentId = params.get("parentId") != null ? Long.parseLong(params.get("parentId").toString()) : null;
        
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        Comment comment = commentService.createComment(user.getId(), targetType, targetId, content, parentId);
        return Result.success(comment);
    }

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getComments(@RequestParam String targetType,
                                                          @RequestParam Long targetId,
                                                          HttpServletRequest request) {
        Long currentUserId = null;
        User currentUser = userService.getCurrentUser(request);
        if (currentUser != null) {
            currentUserId = currentUser.getId();
        }
        List<Map<String, Object>> comments = commentService.getCommentsByTarget(targetType, targetId, currentUserId);
        return Result.success(comments);
    }

    @GetMapping("/replies")
    public Result<List<Comment>> getReplies(@RequestParam Long parentId) {
        List<Comment> replies = commentService.getReplies(parentId);
        return Result.success(replies);
    }

    @GetMapping("/count")
    public Result<Map<String, Integer>> getCommentCount(@RequestParam String targetType,
                                                        @RequestParam Long targetId) {
        Integer count = commentService.getCommentCount(targetType, targetId);
        Map<String, Integer> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    @PostMapping("/like/{id}")
    public Result<Map<String, Object>> toggleLike(HttpServletRequest request,
                                                   @PathVariable Long id) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        Map<String, Object> result = commentService.toggleLike(id, user.getId());
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteComment(HttpServletRequest request, @PathVariable Long id) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        commentService.deleteComment(id);
        return Result.success("删除成功");
    }

    @GetMapping("/my/list")
    public Result<List<Map<String, Object>>> getMyComments(HttpServletRequest request) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        List<Map<String, Object>> comments = commentService.getCommentsByUserId(user.getId());
        return Result.success(comments);
    }

    // ========== 管理员接口 ==========

    @GetMapping("/admin/list")
    public Result<List<Map<String, Object>>> adminGetAllComments(
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) Long targetId,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        User user = userService.getCurrentUser(request);
        if (user == null || user.getRole() != 3) {
            return Result.fail("无权限访问");
        }
        List<Map<String, Object>> comments = commentService.getAllCommentsForAdmin(targetType, targetId, keyword);
        return Result.success(comments);
    }

    @DeleteMapping("/admin/{id}")
    public Result<String> adminDeleteComment(HttpServletRequest request, @PathVariable Long id) {
        User user = userService.getCurrentUser(request);
        if (user == null || user.getRole() != 3) {
            return Result.fail("无权限访问");
        }
        commentService.deleteComment(id);
        return Result.success("删除成功");
    }
}
