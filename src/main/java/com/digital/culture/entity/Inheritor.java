package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

@Data
@TableName("inheritor")
public class Inheritor {
    @TableId(type = IdType.AUTO)
    private Long id; // 主键

    @NotBlank(message = "传承人姓名不能为空") // 参数校验
    private String name; // 传承人姓名

    private String phone; // 联系方式

    @NotNull(message = "关联非遗项目ID不能为空") // 参数校验
    private Long cultureId; // 关联非遗项目ID

    private String intro; // 传承人简介
    private Long userId; // 关联用户账号ID
    private String background; // 传承背景
    private String level; // 级别（如国家级、省级）
    private Integer status; // 状态：0-待审核，1-通过，2-禁用
    private String avatarUrl; // 传承人头像URL
    private Date createTime; // 创建时间
    private Date updateTime; // 更新时间
}