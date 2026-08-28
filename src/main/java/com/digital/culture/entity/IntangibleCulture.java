package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("intangible_culture")
public class IntangibleCulture {
    @TableId(type = IdType.AUTO)
    private Long id; // 主键
    private String name; // 非遗名称（如剪纸、昆曲）
    private String type; // 类型（如民间艺术、传统戏剧）
    private String intro; // 简介
    private String description; // 详细介绍
    private String coverUrl; // 封面图片URL（可选）
    private Long creatorId; // 创建人ID（关联user表）
    private String tags; // 标签（逗号分隔，如"民间艺术,剪纸,手工"）
    private Integer status; // 状态：0-待审核，1-已发布，2-已下架
    private Integer viewCount; // 浏览量
    private Long categoryId; // 关联分类ID
    private Date createTime; // 创建时间
    private Date updateTime; // 更新时间
}