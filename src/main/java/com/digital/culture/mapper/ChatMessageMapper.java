package com.digital.culture.mapper;

import com.digital.culture.entity.ChatMessage;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ChatMessageMapper {

    @Insert("INSERT INTO chat_message (room_id, sender_id, sender_name, sender_role, content, create_time) VALUES (#{roomId}, #{senderId}, #{senderName}, #{senderRole}, #{content}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatMessage chatMessage);

    @Select("SELECT m.id, m.room_id as roomId, m.sender_id as senderId, COALESCE(m.sender_name, u.username) as senderName, COALESCE(m.sender_role, u.role) as senderRole, m.content, m.create_time as createTime FROM chat_message m LEFT JOIN user u ON m.sender_id = u.id WHERE m.room_id = #{roomId} ORDER BY m.create_time ASC")
    List<ChatMessage> selectByRoomId(Long roomId);

    @Select("SELECT m.id, m.room_id as roomId, m.sender_id as senderId, COALESCE(m.sender_name, u.username) as senderName, COALESCE(m.sender_role, u.role) as senderRole, m.content, m.create_time as createTime FROM chat_message m LEFT JOIN user u ON m.sender_id = u.id WHERE m.room_id = #{roomId} ORDER BY m.create_time DESC LIMIT #{limit}")
    List<ChatMessage> selectRecentByRoomId(@Param("roomId") Long roomId, @Param("limit") int limit);

    @Delete("DELETE FROM chat_message WHERE room_id = #{roomId}")
    int deleteByRoomId(Long roomId);
}
