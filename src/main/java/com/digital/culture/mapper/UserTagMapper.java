package com.digital.culture.mapper;

import com.digital.culture.entity.UserTag;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserTagMapper {

    @Insert("INSERT INTO user_tag (user_id, tag, weight, update_time) VALUES (#{userId}, #{tag}, #{weight}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserTag userTag);

    @Select("SELECT id, user_id as userId, tag, weight, update_time as updateTime FROM user_tag WHERE user_id = #{userId} ORDER BY weight DESC")
    List<UserTag> selectByUserId(Long userId);

    @Select("SELECT id, user_id as userId, tag, weight, update_time as updateTime FROM user_tag WHERE user_id = #{userId} AND tag = #{tag}")
    UserTag selectByUserIdAndTag(@Param("userId") Long userId, @Param("tag") String tag);

    @Update("UPDATE user_tag SET weight = #{weight}, update_time = NOW() WHERE id = #{id}")
    int updateWeight(@Param("id") Long id, @Param("weight") Double weight);

    @Delete("DELETE FROM user_tag WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);

    @Delete("DELETE FROM user_tag WHERE id = #{tagId} AND user_id = #{userId}")
    int deleteByIdAndUserId(@Param("tagId") Long tagId, @Param("userId") Long userId);
}
