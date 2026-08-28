package com.digital.culture.mapper;

import com.digital.culture.entity.Comment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface CommentMapper {

    @Insert("INSERT INTO comment (user_id, target_type, target_id, content, parent_id, likes, status, create_time, update_time) " +
            "VALUES (#{userId}, #{targetType}, #{targetId}, #{content}, #{parentId}, #{likes}, #{status}, #{createTime}, #{updateTime})")
    int insert(Comment comment);

    @Select("SELECT id, user_id as userId, target_type as targetType, target_id as targetId, content, parent_id as parentId, likes, status, create_time as createTime, update_time as updateTime FROM comment WHERE id = #{id}")
    Comment selectById(Long id);

    @Update("<script>" +
            "UPDATE comment SET update_time = NOW()" +
            "<if test='content != null'>, content = #{content}</if>" +
            "<if test='status != null'>, status = #{status}</if>" +
            "<if test='likes != null'>, likes = #{likes}</if>" +
            " WHERE id = #{id}" +
            "</script>")
    int updateById(Comment comment);

    @Select("SELECT c.id, c.user_id as userId, c.target_type as targetType, c.target_id as targetId, c.content, c.parent_id as parentId, c.likes, c.status, c.create_time as createTime, c.update_time as updateTime, u.username as username, u.avatar as avatar FROM comment c LEFT JOIN user u ON c.user_id = u.id WHERE c.target_type = #{targetType} AND c.target_id = #{targetId} AND c.parent_id IS NULL AND c.status = 1 ORDER BY c.create_time DESC")
    List<Map<String, Object>> selectByTargetWithUser(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Select("SELECT c.id, c.user_id as userId, c.target_type as targetType, c.target_id as targetId, c.content, c.parent_id as parentId, c.likes, c.status, c.create_time as createTime, c.update_time as updateTime, u.username as username, u.avatar as avatar FROM comment c LEFT JOIN user u ON c.user_id = u.id WHERE c.parent_id = #{parentId} AND c.status = 1 ORDER BY c.create_time ASC")
    List<Map<String, Object>> selectByParentIdWithUser(@Param("parentId") Long parentId);

    @Select("SELECT COUNT(*) FROM comment WHERE target_type = #{targetType} AND target_id = #{targetId} AND status = 1")
    Integer countByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Update("UPDATE comment SET likes = likes + 1 WHERE id = #{commentId}")
    void incrementLikes(@Param("commentId") Long commentId);

    @Update("UPDATE comment SET likes = GREATEST(likes - 1, 0) WHERE id = #{commentId}")
    void decrementLikes(@Param("commentId") Long commentId);

    @Select("SELECT id, user_id as userId, target_type as targetType, target_id as targetId, content, parent_id as parentId, likes, status, create_time as createTime, update_time as updateTime FROM comment WHERE user_id = #{userId} AND status = 1 ORDER BY create_time DESC LIMIT #{limit}")
    List<Comment> selectByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);

    @Select("SELECT id, user_id, target_type as targetType, target_id as targetId, content, parent_id as parentId, likes, status, create_time as createTime, update_time as updateTime FROM comment ORDER BY create_time DESC")
    List<Comment> selectAllComments();

    @Select("SELECT id, user_id, target_type as targetType, target_id as targetId, content, parent_id as parentId, likes, status, create_time as createTime, update_time as updateTime FROM comment WHERE content LIKE CONCAT('%', #{keyword}, '%') ORDER BY create_time DESC")
    List<Comment> selectByKeyword(@Param("keyword") String keyword);

    // 管理员查询：关联用户表获取用户名
    @Select("SELECT c.id, c.user_id as userId, c.target_type as targetType, c.target_id as targetId, c.content, c.parent_id as parentId, c.likes, c.status, c.create_time as createTime, c.update_time as updateTime, u.username as username FROM comment c LEFT JOIN user u ON c.user_id = u.id ORDER BY c.create_time DESC")
    List<Map<String, Object>> selectAllCommentsWithUser();

    @Select("SELECT c.id, c.user_id as userId, c.target_type as targetType, c.target_id as targetId, c.content, c.parent_id as parentId, c.likes, c.status, c.create_time as createTime, c.update_time as updateTime, u.username as username FROM comment c LEFT JOIN user u ON c.user_id = u.id WHERE c.content LIKE CONCAT('%', #{keyword}, '%') ORDER BY c.create_time DESC")
    List<Map<String, Object>> selectByKeywordWithUser(@Param("keyword") String keyword);
}
