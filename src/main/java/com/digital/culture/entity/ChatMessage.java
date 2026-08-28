package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("chat_message")
public class ChatMessage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long roomId; // 所属房间ID
    private Long senderId; // 发送者用户ID
    private String senderName; // 发送者名称
    private Integer senderRole; // 发送者系统角色：1-普通用户，2-传承人，3-管理员
    private Long receiverId; // 接收者用户ID
    private String content; // 消息内容
    private Date createTime;
}
