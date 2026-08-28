package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("learning_record")
public class LearningRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId; // 用户ID
    private Long cultureId; // 非遗项目ID
    private Long videoId; // 视频ID（可选）
    private Integer duration; // 学习时长（秒）
    private Integer progress; // 学习进度（百分比或秒）
    private Date lastViewTime; // 上次观看时间
    private Date createTime;
}
