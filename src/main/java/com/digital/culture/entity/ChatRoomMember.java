package com.digital.culture.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("chat_room_member")
public class ChatRoomMember {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long roomId;
    private Long userId;
    private String username; // 用户名
    private Integer role; // 房间角色：0-普通成员，1-管理员，2-群主

    @TableField(exist = false)
    private Integer userRole; // 系统角色（非数据库字段，用于API返回）：1-普通用户，2-传承人，3-管理员

    private Date createTime;
}
