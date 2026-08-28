package com.digital.culture.mapper;

import com.digital.culture.entity.Favorite;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface FavoriteMapper {

        @Insert("INSERT INTO favorite (user_id, type, target_id, create_time) VALUES (#{userId}, #{type}, #{targetId}, NOW())")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(Favorite favorite);

        @Select("SELECT * FROM favorite WHERE user_id = #{userId} AND type = #{type} AND target_id = #{targetId}")
        Favorite findByUserAndTarget(@Param("userId") Long userId, @Param("type") Integer type,
                        @Param("targetId") Long targetId);

        @Select("SELECT target_id FROM favorite WHERE user_id = #{userId} AND type = #{type}")
        List<Long> findTargetIdsByUserAndType(@Param("userId") Long userId, @Param("type") Integer type);

        @Delete("DELETE FROM favorite WHERE user_id = #{userId} AND type = #{type} AND target_id = #{targetId}")
        int deleteByUserAndTarget(@Param("userId") Long userId, @Param("type") Integer type,
                        @Param("targetId") Long targetId);

        @Select("SELECT COUNT(*) FROM favorite WHERE user_id = #{userId} AND type = #{type}")
        int countByUserAndType(@Param("userId") Long userId, @Param("type") Integer type);
}
