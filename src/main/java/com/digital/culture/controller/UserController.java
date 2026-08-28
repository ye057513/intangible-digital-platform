package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.LearningRecord;
import com.digital.culture.entity.User;
import com.digital.culture.service.LearningRecordService;
import com.digital.culture.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private LearningRecordService learningRecordService;

    // 登录接口：接收 JSON 体，包含 account 和 password 两个字段
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest loginRequest) {
        // 调用：account + password 两个 String 参数
        return userService.login(loginRequest.getAccount(), loginRequest.getPassword());
    }

    // 注册接口
    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        return userService.register(user);
    }

    // 获取当前用户信息
    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return userService.getUserInfo(userId);
    }

    // 修改个人信息
    @PutMapping("/update")
    public Result<String> updateUserInfo(@RequestBody User user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        return userService.updateUserInfo(user);
    }

    // 更新用户头像
    @PutMapping("/avatar")
    public Result<String> updateAvatar(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String avatarUrl = params.get("avatarUrl");
        return userService.updateAvatar(userId, avatarUrl);
    }

    // 修改密码
    @PutMapping("/password")
    public Result<String> changePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        return userService.changePassword(userId, oldPassword, newPassword);
    }

    // 查询学习记录
    @GetMapping("/learning-records")
    public Result<List<LearningRecord>> getLearningRecords(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return learningRecordService.getRecordsByUserId(userId);
    }

    // 记录学习行为
    @PostMapping("/learning-records")
    public Result<String> addLearningRecord(@RequestBody LearningRecord record, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        record.setUserId(userId);
        return learningRecordService.addRecord(record);
    }

    // 重置密码（忘记密码功能）
    @PostMapping("/password/reset")
    public Result<String> resetPassword(@RequestBody Map<String, String> params) {
        String account = params.get("account");
        String phone = params.get("phone");
        String newPassword = params.get("newPassword");
        return userService.resetPassword(account, phone, newPassword);
    }
}

// 登录请求 DTO：封装 account 和 password
class LoginRequest {
    private String account;
    private String password;

    // Getter 方法（必须提供，否则 Spring 无法读取）
    public String getAccount() {
        return account;
    }

    public String getPassword() {
        return password;
    }

    // Setter 方法（可选，用于接收请求体）
    public void setAccount(String account) {
        this.account = account;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}