package com.digital.culture.mapper;

import com.digital.culture.entity.Material;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface MaterialMapper {

        @Insert("INSERT INTO material (name, culture_id, material_usage, source, material_description, uploader_id, create_time, update_time) VALUES (#{name}, #{cultureId}, #{usage}, #{source}, #{description}, #{uploaderId}, NOW(), NOW())")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(Material material);

        @Select("SELECT * FROM material WHERE id = #{id}")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "material_usage", property = "usage"),
                        @Result(column = "source", property = "source"),
                        @Result(column = "material_description", property = "description"),
                        @Result(column = "image_url", property = "imageUrl"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        Material selectById(Long id);

        @Select("SELECT * FROM material WHERE culture_id = #{cultureId} ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "material_usage", property = "usage"),
                        @Result(column = "source", property = "source"),
                        @Result(column = "material_description", property = "description"),
                        @Result(column = "image_url", property = "imageUrl"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Material> selectByCultureId(Long cultureId);

        @Select("SELECT * FROM material ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "material_usage", property = "usage"),
                        @Result(column = "source", property = "source"),
                        @Result(column = "material_description", property = "description"),
                        @Result(column = "image_url", property = "imageUrl"),
                        @Result(column = "uploader_id", property = "uploaderId"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Material> selectAll();

        @Select("SELECT * FROM material WHERE uploader_id = #{uploaderId} ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "name", property = "name"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "material_usage", property = "usage"),
                        @Result(column = "source", property = "source"),
                        @Result(column = "material_description", property = "description"),
                        @Result(column = "image_url", property = "imageUrl"),
                        @Result(column = "uploader_id", property = "uploaderId"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Material> selectByUploaderId(Long uploaderId);

        @Update("UPDATE material SET name = #{name}, culture_id = #{cultureId}, material_usage = #{usage}, source = #{source}, material_description = #{description}, update_time = NOW() WHERE id = #{id}")
        int update(Material material);

        @Delete("DELETE FROM material WHERE id = #{id}")
        int deleteById(Long id);

        // 更新材料图片
        @Update("UPDATE material SET image_url = #{imageUrl}, update_time = NOW() WHERE id = #{id}")
        int updateImage(@Param("id") Long id, @Param("imageUrl") String imageUrl);
}