package com.digital.culture.service.impl;

import com.digital.culture.common.jwt.JwtUtil;
import com.digital.culture.common.result.Result;
import com.digital.culture.entity.User;
import com.digital.culture.entity.Inheritor;
import com.digital.culture.mapper.UserMapper;
import com.digital.culture.mapper.InheritorMapper;
import com.digital.culture.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private InheritorMapper inheritorMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Result<String> login(String account, String password) {
        User existUser = userMapper.selectByAccount(account);
        if (existUser == null) {
            return Result.fail("账号不存在");
        }
        if (!passwordEncoder.matches(password, existUser.getPassword())) {
            return Result.fail("密码错误");
        }
        if (existUser.getRole() != null && existUser.getRole() == 2) {
            Inheritor inheritor = inheritorMapper.selectByUserId(existUser.getId());
            if (inheritor != null && inheritor.getStatus() != null && inheritor.getStatus() != 1) {
                return Result.fail("传承人账号待审核或已被禁用，请联系管理员");
            }
            // 如果没有找到传承人记录，仍然允许登录
        }

        Integer effectiveAdminType = existUser.getAdminType();
        if (existUser.getRole() != null && existUser.getRole() == 3
                && (effectiveAdminType == null || effectiveAdminType < 1)) {
            effectiveAdminType = 1;
        }

        String token = jwtUtil.generateToken(existUser.getId(), existUser.getRole(), effectiveAdminType,
                existUser.getUsername());
        return Result.success(token);
    }

    @Override
    public Result<String> register(User user) {
        String password = user.getPassword();
        if (password == null || password.length() < 6 || !password.matches("^(?=.*[a-zA-Z])(?=.*\\d).+$")) {
            return Result.fail("密码至少6位，且包含字母和数字");
        }

        User existUser = userMapper.selectByPhone(user.getPhone());
        if (existUser != null) {
            return Result.fail("手机号已注册");
        }

        String encodedPassword = passwordEncoder.encode(password);
        user.setPassword(encodedPassword);

        int rows = userMapper.insert(user);
        if (rows > 0) {
            if (user.getRole() != null && user.getRole() == 2) {
                Inheritor inheritor = new Inheritor();
                inheritor.setName(user.getInheritorName());
                inheritor.setIntro(user.getInheritorIntro());
                inheritor.setLevel(user.getInheritorLevel());
                inheritor.setUserId(user.getId());
                inheritor.setStatus(0);
                inheritorMapper.insert(inheritor);
            }
            return Result.success("注册成功");
        }
        return Result.fail("注册失败");
    }

    @Override
    public Result<User> getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        user.setPassword(null); // 安全考虑，置空密码
        return Result.success(user);
    }

    @Override
    public Result<String> updateUserInfo(User user) {
        if (user.getId() == null) {
            return Result.fail("用户ID不能为空");
        }
        int rows = userMapper.updateUser(user);
        return rows > 0 ? Result.success("更新成功") : Result.fail("更新失败");
    }

    @Override
    public Result<String> changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.fail("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.fail("原密码错误");
        }

        // 验证新密码强度
        if (newPassword == null || newPassword.length() < 6 || !newPassword.matches("^(?=.*[a-zA-Z])(?=.*\\d).+$")) {
            return Result.fail("新密码至少6位，且包含字母和数字");
        }

        // 加密新密码并更新
        String encodedPassword = passwordEncoder.encode(newPassword);
        int rows = userMapper.updatePassword(userId, encodedPassword);
        return rows > 0 ? Result.success("密码修改成功") : Result.fail("密码修改失败");
    }

    @Override
    public Result<String> resetPassword(String account, String phone, String newPassword) {
        User user = userMapper.selectByAccount(account);
        if (user == null) {
            return Result.fail("账号不存在");
        }

        // 校验手机号是否匹配
        if (!phone.equals(user.getPhone())) {
            return Result.fail("账号与手机号不匹配，无法重置密码");
        }

        // 验证新密码强度
        if (newPassword == null || newPassword.length() < 6 || !newPassword.matches("^(?=.*[a-zA-Z])(?=.*\\d).+$")) {
            return Result.fail("新密码至少6位，且包含字母和数字");
        }

        // 加密新密码并更新
        String encodedPassword = passwordEncoder.encode(newPassword);
        int rows = userMapper.updatePassword(user.getId(), encodedPassword);
        return rows > 0 ? Result.success("密码重置成功，请重新登录") : Result.fail("密码重置失败");
    }

    @Override
    public Result<String> updateAvatar(Long userId, String avatarUrl) {
        if (userId == null || avatarUrl == null || avatarUrl.isEmpty()) {
            return Result.fail("用户ID和头像URL不能为空");
        }
        int rows = userMapper.updateAvatar(userId, avatarUrl);
        return rows > 0 ? Result.success("头像更新成功") : Result.fail("头像更新失败");
    }

    @Override
    public User getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return null;
        }
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
}