package com.digital.culture.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.digital.culture.entity.Notification;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    @Insert("INSERT INTO notification (user_id, title, content, type, target_id, is_read, create_time, update_time) " +
            "VALUES (#{userId}, #{title}, #{content}, #{type}, #{targetId}, #{isRead}, #{createTime}, #{updateTime})")
    int insertNotification(Notification notification);

    @Select("SELECT id, user_id as userId, title, content, type, target_id as targetId, is_read as isRead, create_time as createTime, update_time as updateTime FROM notification WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT #{limit}")
    List<Notification> selectByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);

    @Select("SELECT COUNT(*) FROM notification WHERE user_id = #{userId} AND is_read = 0")
    Integer countUnread(@Param("userId") Long userId);

    @Select("UPDATE notification SET is_read = 1 WHERE user_id = #{userId}")
    void markAllRead(@Param("userId") Long userId);

    @Select("UPDATE notification SET is_read = 1, update_time = NOW() WHERE id = #{id}")
    int markAsReadById(@Param("id") Long id);

    @Select("SELECT id, user_id as userId, title, content, type, target_id as targetId, is_read as isRead, create_time as createTime, update_time as updateTime FROM notification WHERE id = #{id}")
    Notification selectNotificationById(@Param("id") Long id);
}