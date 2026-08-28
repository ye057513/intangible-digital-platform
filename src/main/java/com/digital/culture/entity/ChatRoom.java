package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("chat_room")
public class ChatRoom {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name; // 房间名称
    private String description; // 房间描述
    private Long cultureId; // 关联非遗项目ID
    private Long ownerId; // 群主ID
    private Integer status; // 状态：0-禁用，1-启用
    private String roomCode; // 房间ID号（6位数字）
    private Integer meetingStatus; // 会议状态：0-无会议，1-会议进行中
    private Long meetingHostId; // 当前会议发起人ID
    private Date meetingStartTime; // 会议开始时间
    private Date createTime;
    private Date updateTime;
}