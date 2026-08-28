package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("video")
public class Video {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title; // 视频标题
    private String videoUrl; // 视频文件URL
    private String coverUrl; // 封面图片URL
    private Long cultureId; // 关联非遗项目ID
    private Long publisherId; // 发布人ID（传承人的userId）
    private Integer status; // 状态：0-待审核，1-已通过，2-已下架
    private String description; // 视频描述
    private Date createTime;
    private Date updateTime;
}
