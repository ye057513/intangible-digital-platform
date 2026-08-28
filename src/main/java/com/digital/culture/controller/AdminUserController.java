package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.User;
import com.digital.culture.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    // 用户列表
    @GetMapping("/list")
    public Result<List<User>> getAllUsers() {
        List<User> users = userMapper.selectAll();
        // 清除密码信息
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    // 管理员列表
    @GetMapping("/admins")
    public Result<List<User>> getAdmins() {
        List<User> admins = userMapper.selectAdmins();
        admins.forEach(u -> u.setPassword(null));
        return Result.success(admins);
    }

    // 冻结/解冻用户
    @PutMapping("/status")
    public Result<String> updateUserStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        int rows = userMapper.updateStatus(id, status);
        if (rows > 0) {
            return Result.success(status == 1 ? "用户已解冻" : "用户已冻结");
        }
        return Result.fail("操作失败");
    }

    // 设置管理员类型（赋予/取消管理员权限）
    @PutMapping("/adminType")
    public Result<String> updateAdminType(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer adminType = Integer.valueOf(params.get("adminType").toString());
        Integer role = params.get("role") != null ? Integer.valueOf(params.get("role").toString()) : 3;

        userMapper.updateAdminType(id, adminType);
        userMapper.updateRole(id, role);

        if (adminType == 1) {
            return Result.success("已设为默认管理员");
        } else if (adminType == 2) {
            return Result.success("已设为授权管理员");
        } else {
            return Result.success("已取消管理员权限");
        }
    }

    // 注销用户
    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        int rows = userMapper.deleteById(id);
        if (rows > 0) {
            return Result.success("用户已注销");
        }
        return Result.fail("注销失败");
    }

    // 更新用户信息
    @PutMapping("/update")
    public Result<String> updateUser(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String username = params.get("username") != null ? params.get("username").toString() : null;
        String phone = params.get("phone") != null ? params.get("phone").toString() : null;
        String email = params.get("email") != null ? params.get("email").toString() : null;
        String bio = params.get("bio") != null ? params.get("bio").toString() : null;

        int rows = userMapper.updateUserByAdmin(id, username, phone, email, bio);
        if (rows > 0) {
            return Result.success("用户信息已更新");
        }
        return Result.fail("更新失败");
    }
}
