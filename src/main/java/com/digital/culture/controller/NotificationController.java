package com.digital.culture.controller;

import com.digital.culture.entity.Notification;
import com.digital.culture.entity.User;
import com.digital.culture.service.NotificationService;
import com.digital.culture.service.UserService;
import com.digital.culture.common.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public Result<List<Notification>> getNotifications(HttpServletRequest request) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        List<Notification> notifications = notificationService.getNotificationsByUserId(user.getId(), 20);
        return Result.success(notifications);
    }

    @GetMapping("/unread/count")
    public Result<Map<String, Integer>> getUnreadCount(HttpServletRequest request) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        Integer count = notificationService.getUnreadCount(user.getId());
        Map<String, Integer> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    @PostMapping("/read/{id}")
    public Result<String> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return Result.success("已标记为已读");
    }

    @PostMapping("/read/all")
    public Result<String> markAllRead(HttpServletRequest request) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        notificationService.markAllRead(user.getId());
        return Result.success("已全部标记为已读");
    }

    // 发送通知给指定用户
    @PostMapping("/send")
    public Result<String> sendNotification(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        User currentUser = userService.getCurrentUser(request);
        if (currentUser == null) {
            return Result.fail("请先登录");
        }
        Long userId = body.get("userId") instanceof Number ? ((Number) body.get("userId")).longValue() : null;
        String title = (String) body.get("title");
        String content = (String) body.get("content");
        String type = (String) body.getOrDefault("type", "SYSTEM");

        if (userId == null || title == null || content == null) {
            return Result.fail("参数不完整");
        }

        notificationService.createNotification(userId, title, content, type, null);
        return Result.success("通知已发送");
    }
}