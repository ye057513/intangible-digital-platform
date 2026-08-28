package com.digital.culture.mapper;

import com.digital.culture.entity.ChatRoomMember;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ChatRoomMemberMapper {

    @Insert("INSERT INTO chat_room_member (room_id, user_id, role, create_time) VALUES (#{roomId}, #{userId}, #{role}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatRoomMember member);

    @Select("SELECT * FROM chat_room_member WHERE id = #{id}")
    ChatRoomMember selectById(Long id);

    @Update("UPDATE chat_room_member SET role = #{role} WHERE id = #{id}")
    int updateById(ChatRoomMember member);

    @Select("SELECT m.id, m.room_id as roomId, m.user_id as userId, m.role, m.create_time as createTime, u.username, u.role as user_role FROM chat_room_member m LEFT JOIN user u ON m.user_id = u.id WHERE m.room_id = #{roomId}")
    List<ChatRoomMember> selectByRoomIdWithUserInfo(Long roomId);

    @Select("SELECT m.id, m.room_id as roomId, m.user_id as userId, m.role, m.create_time as createTime, u.username FROM chat_room_member m LEFT JOIN user u ON m.user_id = u.id WHERE m.room_id = #{roomId}")
    List<ChatRoomMember> selectByRoomId(Long roomId);

    @Select("SELECT m.id, m.room_id as roomId, m.user_id as userId, m.role, m.create_time as createTime, u.username, u.role as user_role FROM chat_room_member m LEFT JOIN user u ON m.user_id = u.id WHERE m.room_id = #{roomId} AND m.user_id = #{userId}")
    ChatRoomMember selectByRoomAndUser(Long roomId, Long userId);

    @Delete("DELETE FROM chat_room_member WHERE room_id = #{roomId}")
    int deleteByRoomId(Long roomId);

    @Delete("DELETE FROM chat_room_member WHERE id = #{id}")
    int deleteById(Long id);
}
