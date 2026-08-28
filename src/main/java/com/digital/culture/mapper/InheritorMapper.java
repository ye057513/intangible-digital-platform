package com.digital.culture.mapper;

import com.digital.culture.entity.Inheritor;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface InheritorMapper {
        // 新增传承人
        @Insert("INSERT INTO inheritor (name, phone, culture_id, intro, user_id, level, status, create_time) " +
                        "VALUES (#{name}, #{phone}, #{cultureId}, #{intro}, #{userId}, #{level}, #{status}, NOW())")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(Inheritor inheritor);

        // 根据非遗ID查询传承人
        @Select("SELECT * FROM inheritor WHERE culture_id = #{cultureId} ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "phone", property = "phone"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "user_id", property = "userId"),
                        @Result(column = "background", property = "background"),
                        @Result(column = "level", property = "level"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "avatar_url", property = "avatarUrl"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Inheritor> selectByCultureId(Long cultureId);

        // 根据ID删除传承人
        @Delete("DELETE FROM inheritor WHERE id = #{id}")
        int deleteById(Long id);

        // 根据ID查询传承人
        @Select("SELECT * FROM inheritor WHERE id = #{id}")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "phone", property = "phone"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "user_id", property = "userId"),
                        @Result(column = "background", property = "background"),
                        @Result(column = "level", property = "level"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "avatar_url", property = "avatarUrl"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        Inheritor selectById(Long id);

        // 根据用户ID查询传承人
        @Select("SELECT * FROM inheritor WHERE user_id = #{userId}")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "phone", property = "phone"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "user_id", property = "userId"),
                        @Result(column = "background", property = "background"),
                        @Result(column = "level", property = "level"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "avatar_url", property = "avatarUrl"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        Inheritor selectByUserId(Long userId);

        // 更新传承人信息
        @Update("UPDATE inheritor SET name = #{name}, phone = #{phone}, intro = #{intro}, background = #{background}, level = #{level}, avatar_url = #{avatarUrl}, update_time = NOW() WHERE id = #{id}")
        int updateInheritor(Inheritor inheritor);

        // 更新传承人状态
        @Update("UPDATE inheritor SET status = #{status}, update_time = NOW() WHERE id = #{id}")
        int updateStatus(@Param("id") Long id, @Param("status") Integer status);

        // 查询所有传承人
        @Select("SELECT * FROM inheritor ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "phone", property = "phone"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "user_id", property = "userId"),
                        @Result(column = "background", property = "background"),
                        @Result(column = "level", property = "level"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "avatar_url", property = "avatarUrl"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Inheritor> selectAll();

        // 查询已通过的传承人
        @Select("SELECT * FROM inheritor WHERE status = 1 ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "phone", property = "phone"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "user_id", property = "userId"),
                        @Result(column = "background", property = "background"),
                        @Result(column = "level", property = "level"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "avatar_url", property = "avatarUrl"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Inheritor> selectApproved();

        // 更新传承人头像
        @Update("UPDATE inheritor SET avatar_url = #{avatarUrl}, update_time = NOW() WHERE id = #{id}")
        int updateAvatar(@Param("id") Long id, @Param("avatarUrl") String avatarUrl);
}