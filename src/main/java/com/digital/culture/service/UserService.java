package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.User;
import jakarta.servlet.http.HttpServletRequest;

public interface UserService {
    // 登录方法
    Result<String> login(String account, String password);

    // 注册方法
    Result<String> register(User user);

    // 获取用户信息
    Result<User> getUserInfo(Long userId);

    // 修改个人信息
    Result<String> updateUserInfo(User user);

    // 修改密码
    Result<String> changePassword(Long userId, String oldPassword, String newPassword);

    // 重置密码（忘记密码功能）
    Result<String> resetPassword(String account, String phone, String newPassword);

    // 更新用户头像
    Result<String> updateAvatar(Long userId, String avatarUrl);

    // 获取当前登录用户
    User getCurrentUser(HttpServletRequest request);
}