package com.digital.culture.controller;

import com.digital.culture.entity.User;
import com.digital.culture.entity.UserTag;
import com.digital.culture.service.UserService;
import com.digital.culture.service.UserTagService;
import com.digital.culture.common.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/tag")
public class UserTagController {

    @Autowired
    private UserTagService userTagService;

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public Result<List<UserTag>> getUserTags(HttpServletRequest request) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        List<UserTag> tags = userTagService.getUserTags(user.getId());
        return Result.success(tags);
    }

    @PostMapping("/add")
    public Result<String> addTag(HttpServletRequest request, @RequestParam String tagName) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        userTagService.addTag(user.getId(), tagName);
        return Result.success("添加成功");
    }

    @DeleteMapping("/{tagId}")
    public Result<String> removeTag(HttpServletRequest request, @PathVariable Long tagId) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        userTagService.removeTag(user.getId(), tagId);
        return Result.success("删除成功");
    }

    @PostMapping("/update")
    public Result<String> updateTags(HttpServletRequest request, @RequestBody List<String> tagNames) {
        User user = userService.getCurrentUser(request);
        if (user == null) {
            return Result.fail("请先登录");
        }
        userTagService.updateTags(user.getId(), tagNames);
        return Result.success("更新成功");
    }
}