package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类（对应user表）
 */
@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id; // 主键

    @TableField("username")
    private String username; // 昵称

    @TableField("password")
    private String password; // 加密密码

    @TableField("email")
    private String email; // 邮箱

    @TableField("phone")
    private String phone; // 手机号

    @TableField("role")
    private Integer role; // 角色：1-用户，2-传承人，3-管理员

    @TableField("status")
    private Integer status; // 状态：0-禁用，1-正常

    @TableField("admin_type")
    private Integer adminType; // 管理员类型：0-非管理员，1-默认管理员，2-授权管理员

    @TableField("avatar")
    private String avatar; // 头像URL

    @TableField("bio")
    private String bio; // 个人简介

    @TableField("create_time")
    private LocalDateTime createTime; // 创建时间

    @TableField("update_time")
    private LocalDateTime updateTime; // 更新时间

    // 传承人注册时传递的额外字段（不存数据库）
    @TableField(exist = false)
    private String inheritorName;

    @TableField(exist = false)
    private Long cultureId;

    @TableField(exist = false)
    private String cultureType;

    @TableField(exist = false)
    private String inheritorIntro;

    @TableField(exist = false)
    private String inheritorLevel;
}
