package com.digital.culture.mapper;

import com.digital.culture.entity.Video;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface VideoMapper {

        @Insert("INSERT INTO video (title, video_url, cover_url, culture_id, publisher_id, status, description, create_time, update_time) VALUES (#{title}, #{videoUrl}, #{coverUrl}, #{cultureId}, #{publisherId}, #{status}, #{description}, NOW(), NOW())")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insert(Video video);

        @Select("SELECT * FROM video WHERE id = #{id}")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "title", property = "title"),
                        @Result(column = "video_url", property = "videoUrl"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "publisher_id", property = "publisherId"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "description", property = "description"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        Video selectById(Long id);

        @Select("SELECT * FROM video WHERE culture_id = #{cultureId} AND status = 1 ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "title", property = "title"),
                        @Result(column = "video_url", property = "videoUrl"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "publisher_id", property = "publisherId"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "description", property = "description"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Video> selectByCultureId(Long cultureId);

        @Select("SELECT * FROM video WHERE publisher_id = #{publisherId} ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "title", property = "title"),
                        @Result(column = "video_url", property = "videoUrl"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "publisher_id", property = "publisherId"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "description", property = "description"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Video> selectByPublisherId(Long publisherId);

        @Select("SELECT * FROM video ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "title", property = "title"),
                        @Result(column = "video_url", property = "videoUrl"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "publisher_id", property = "publisherId"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "description", property = "description"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Video> selectAll();

        @Update("UPDATE video SET status = #{status}, update_time = NOW() WHERE id = #{id}")
        int updateStatus(@Param("id") Long id, @Param("status") Integer status);

        @Delete("DELETE FROM video WHERE id = #{id}")
        int deleteById(Long id);

        @Update("UPDATE video SET title = #{title}, video_url = #{videoUrl}, cover_url = #{coverUrl}, culture_id = #{cultureId}, description = #{description}, update_time = NOW() WHERE id = #{id}")
        int update(Video video);

        @Select("SELECT * FROM video WHERE status = 1 ORDER BY create_time DESC")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "title", property = "title"),
                        @Result(column = "video_url", property = "videoUrl"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "publisher_id", property = "publisherId"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "description", property = "description"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Video> selectApprovedVideos();

        @Select("SELECT * FROM video WHERE status = 1 ORDER BY view_count DESC, create_time DESC LIMIT 10")
        @Results({
                        @Result(column = "id", property = "id"),
                        @Result(column = "title", property = "title"),
                        @Result(column = "video_url", property = "videoUrl"),
                        @Result(column = "cover_url", property = "coverUrl"),
                        @Result(column = "culture_id", property = "cultureId"),
                        @Result(column = "publisher_id", property = "publisherId"),
                        @Result(column = "status", property = "status"),
                        @Result(column = "description", property = "description"),
                        @Result(column = "create_time", property = "createTime"),
                        @Result(column = "update_time", property = "updateTime")
        })
        List<Video> selectHotVideos();
}