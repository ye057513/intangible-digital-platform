package com.digital.culture.mapper;

import com.digital.culture.entity.ChatRoom;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ChatRoomMapper {

    @Insert("INSERT INTO chat_room (name, description, culture_id, owner_id, status, room_code, create_time, update_time) VALUES (#{name}, #{description}, #{cultureId}, #{ownerId}, #{status}, #{roomCode}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatRoom chatRoom);

    @Select("SELECT * FROM chat_room WHERE id = #{id}")
    @Results({
            @Result(column = "id", property = "id"),
            @Result(column = "name", property = "name"),
            @Result(column = "description", property = "description"),
            @Result(column = "culture_id", property = "cultureId"),
            @Result(column = "owner_id", property = "ownerId"),
            @Result(column = "status", property = "status"),
            @Result(column = "room_code", property = "roomCode"),
            @Result(column = "meeting_status", property = "meetingStatus"),
            @Result(column = "meeting_host_id", property = "meetingHostId"),
            @Result(column = "meeting_start_time", property = "meetingStartTime"),
            @Result(column = "create_time", property = "createTime"),
            @Result(column = "update_time", property = "updateTime")
    })
    ChatRoom selectById(Long id);

    @Select("SELECT * FROM chat_room WHERE room_code = #{roomCode}")
    @Results({
            @Result(column = "id", property = "id"),
            @Result(column = "name", property = "name"),
            @Result(column = "description", property = "description"),
            @Result(column = "culture_id", property = "cultureId"),
            @Result(column = "owner_id", property = "ownerId"),
            @Result(column = "status", property = "status"),
            @Result(column = "room_code", property = "roomCode"),
            @Result(column = "meeting_status", property = "meetingStatus"),
            @Result(column = "meeting_host_id", property = "meetingHostId"),
            @Result(column = "meeting_start_time", property = "meetingStartTime"),
            @Result(column = "create_time", property = "createTime"),
            @Result(column = "update_time", property = "updateTime")
    })
    ChatRoom selectByRoomCode(String roomCode);

    @Select("SELECT * FROM chat_room WHERE status = 1 ORDER BY create_time DESC")
    List<ChatRoom> selectAllActive();

    @Select("SELECT * FROM chat_room ORDER BY create_time DESC")
    List<ChatRoom> selectAll();

    @Select("SELECT * FROM chat_room WHERE owner_id = #{ownerId} ORDER BY create_time DESC")
    @Results({
            @Result(column = "id", property = "id"),
            @Result(column = "name", property = "name"),
            @Result(column = "description", property = "description"),
            @Result(column = "culture_id", property = "cultureId"),
            @Result(column = "owner_id", property = "ownerId"),
            @Result(column = "status", property = "status"),
            @Result(column = "room_code", property = "roomCode"),
            @Result(column = "create_time", property = "createTime"),
            @Result(column = "update_time", property = "updateTime")
    })
    List<ChatRoom> selectByOwnerId(Long ownerId);

    @Update("UPDATE chat_room SET name = #{name}, description = #{description}, culture_id = #{cultureId}, owner_id = #{ownerId}, status = #{status}, room_code = #{roomCode}, update_time = NOW() WHERE id = #{id}")
    int update(ChatRoom chatRoom);

    @Update("UPDATE chat_room SET meeting_status = #{meetingStatus}, meeting_host_id = #{meetingHostId}, meeting_start_time = #{meetingStartTime}, update_time = NOW() WHERE id = #{id}")
    int updateMeetingStatus(ChatRoom chatRoom);

    @Delete("DELETE FROM chat_room WHERE id = #{id}")
    int deleteById(Long id);
}