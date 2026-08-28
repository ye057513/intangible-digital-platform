package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("material")
public class Material {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name; // 材料名称
    private Long cultureId; // 关联非遗项目ID
    @TableField("material_usage")
    private String usage; // 用途
    private String source; // 获取渠道
    @TableField("material_description")
    private String description; // 详细描述
    private String imageUrl; // 材料图片URL
    private Long uploaderId; // 上传者ID（传承人ID）
    private Date createTime;
    private Date updateTime;
}
