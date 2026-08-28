package com.digital.culture.mapper;

import com.digital.culture.entity.CultureCategory;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CultureCategoryMapper {

    @Insert("INSERT INTO culture_category (name, parent_id, level, sort_order, status, create_time, update_time) " +
            "VALUES (#{name}, #{parentId}, #{level}, #{sortOrder}, #{status}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CultureCategory category);

    @Select("SELECT * FROM culture_category WHERE id = #{id}")
    CultureCategory selectById(Long id);

    @Select("SELECT * FROM culture_category WHERE parent_id = #{parentId} AND status = 1 ORDER BY sort_order ASC")
    List<CultureCategory> selectByParentId(Long parentId);

    @Select("SELECT * FROM culture_category ORDER BY sort_order ASC")
    @Results({
            @Result(column = "id", property = "id"),
            @Result(column = "name", property = "name"),
            @Result(column = "parent_id", property = "parentId"),
            @Result(column = "level", property = "level"),
            @Result(column = "sort_order", property = "sortOrder"),
            @Result(column = "status", property = "status"),
            @Result(column = "create_time", property = "createTime"),
            @Result(column = "update_time", property = "updateTime")
    })
    List<CultureCategory> selectAll();

    @Update("UPDATE culture_category SET name = #{name}, parent_id = #{parentId}, level = #{level}, " +
            "sort_order = #{sortOrder}, status = #{status}, update_time = NOW() WHERE id = #{id}")
    int update(CultureCategory category);

    @Delete("DELETE FROM culture_category WHERE id = #{id}")
    int deleteById(Long id);

    @Select("SELECT * FROM culture_category WHERE parent_id = #{parentId} ORDER BY sort_order ASC")
    List<CultureCategory> selectByParentIdAll(Long parentId);

    @Select("SELECT * FROM culture_category WHERE name LIKE CONCAT('%', #{name}, '%') ORDER BY sort_order ASC")
    List<CultureCategory> selectByName(String name);
}
