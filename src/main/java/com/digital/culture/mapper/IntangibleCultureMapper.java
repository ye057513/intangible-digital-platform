package com.digital.culture.mapper;

import com.digital.culture.entity.IntangibleCulture;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface IntangibleCultureMapper {

        // 新增非遗项目
        @Insert("INSERT INTO intangible_culture (name, type, intro, cover_url, creator_id, category_id, create_time, update_time) "
                        +
                        "VALUES (#{name}, #{type}, #{intro}, #{coverUrl}, #{creatorId}, #{categoryId}, NOW(), NOW())")
        int insert(IntangibleCulture culture);

        // 查询所有非遗项目（前台/后台通用）
        @Select("SELECT * FROM intangible_culture ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "type", property = "type"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "creator_id", property = "creatorId"),
                        @Result(column = "tags", property = "tags"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "view_count", property = "viewCount"),
                        @Result(column = "category_id", property = "categoryId"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<IntangibleCulture> selectAll();

        // 根据ID查询非遗项目
        @Select("SELECT * FROM intangible_culture WHERE id = #{id}")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "type", property = "type"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "creator_id", property = "creatorId"),
                        @Result(column = "tags", property = "tags"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "view_count", property = "viewCount"),
                        @Result(column = "category_id", property = "categoryId"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        IntangibleCulture selectById(Long id);

        // 修改非遗项目
        @Update("UPDATE intangible_culture SET name=#{name}, type=#{type}, intro=#{intro}, cover_url=#{coverUrl}, category_id=#{categoryId}, update_time=NOW() WHERE id=#{id}")
        int update(IntangibleCulture culture);

        // 删除非遗项目（仅管理员）
        @Delete("DELETE FROM intangible_culture WHERE id = #{id}")
        int deleteById(Long id);

        // 增加浏览次数
        @Update("UPDATE intangible_culture SET view_count = view_count + 1 WHERE id = #{id}")
        int incrementViewCount(Long id);

        // 根据标签查询已发布的非遗项目
        @Select("SELECT * FROM intangible_culture WHERE status = 1 AND tags LIKE CONCAT('%', #{tag}, '%') ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "type", property = "type"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "creator_id", property = "creatorId"),
                        @Result(column = "tags", property = "tags"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "view_count", property = "viewCount"),
                        @Result(column = "category_id", property = "categoryId"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<IntangibleCulture> selectByTag(String tag);

        // 查询所有已发布的非遗项目
        @Select("SELECT * FROM intangible_culture WHERE status = 1 ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "type", property = "type"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "creator_id", property = "creatorId"),
                        @Result(column = "tags", property = "tags"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "view_count", property = "viewCount"),
                        @Result(column = "category_id", property = "categoryId"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<IntangibleCulture> selectAllPublished();

        // 根据类型查询已发布的非遗项目
        @Select("SELECT * FROM intangible_culture WHERE status = 1 AND type = #{type} ORDER BY create_time DESC LIMIT 10")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "type", property = "type"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "creator_id", property = "creatorId"),
                        @Result(column = "tags", property = "tags"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "view_count", property = "viewCount"),
                        @Result(column = "category_id", property = "categoryId"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<IntangibleCulture> selectByType(String type);

        // 获取浏览量最高的已发布非遗项目
        @Select("SELECT * FROM intangible_culture WHERE status = 1 ORDER BY view_count DESC LIMIT 10")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "type", property = "type"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "creator_id", property = "creatorId"),
                        @Result(column = "tags", property = "tags"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "view_count", property = "viewCount"),
                        @Result(column = "category_id", property = "categoryId"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<IntangibleCulture> selectHotCulture();

        // 按名称搜索非遗项目
        @Select("SELECT * FROM intangible_culture WHERE status = 1 AND (name LIKE CONCAT('%', #{keyword}, '%') OR intro LIKE CONCAT('%', #{keyword}, '%')) ORDER BY view_count DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "type", property = "type"),
                        @Result(column = "intro", property = "intro"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "creator_id", property = "creatorId"),
                        @Result(column = "tags", property = "tags"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "view_count", property = "viewCount"),
                        @Result(column = "category_id", property = "categoryId"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<IntangibleCulture> searchByName(String keyword);

        // 更新项目封面
        @Update("UPDATE intangible_culture SET cover_url = #{coverUrl}, update_time = NOW() WHERE id = #{id}")
        int updateCover(@Param("id") Long id, @Param("coverUrl") String coverUrl);
}