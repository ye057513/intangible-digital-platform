package com.digital.culture.mapper;

import com.digital.culture.entity.LearningRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface LearningRecordMapper {

    @Insert("INSERT INTO learning_record (user_id, culture_id, video_id, duration, progress, last_view_time, create_time) " +
            "VALUES (#{userId}, #{cultureId}, #{videoId}, #{duration}, #{progress}, #{lastViewTime}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(LearningRecord record);

    @Select("SELECT * FROM learning_record WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<LearningRecord> selectByUserId(Long userId);

    @Select("SELECT culture_id, COUNT(*) as count FROM learning_record WHERE user_id = #{userId} GROUP BY culture_id ORDER BY count DESC")
    List<Map<String, Object>> selectCultureCountByUserId(Long userId);

    @Select("SELECT * FROM learning_record WHERE user_id = #{userId} AND culture_id = #{cultureId} LIMIT 1")
    LearningRecord selectByUserAndCulture(@Param("userId") Long userId, @Param("cultureId") Long cultureId);

    @Update("UPDATE learning_record SET duration = #{duration}, progress = #{progress}, last_view_time = #{lastViewTime} WHERE id = #{id}")
    int updateById(LearningRecord record);

    @Select("SELECT COUNT(*) FROM learning_record")
    Long selectCount(@Param("param") Object param);
}
