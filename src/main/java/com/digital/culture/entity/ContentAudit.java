package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("content_audit")
public class ContentAudit {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String targetType; // 审核目标类型：video/culture
    private Long targetId; // 审核目标ID
    private Integer status; // 审核状态：0-待审核，1-通过，2-拒绝
    private Long auditorId; // 审核员ID
    private String remark; // 审核备注
    private Date createTime;
}
