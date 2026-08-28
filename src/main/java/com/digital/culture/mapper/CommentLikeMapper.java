package com.digital.culture.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.digital.culture.entity.CommentLike;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CommentLikeMapper extends BaseMapper<CommentLike> {

    @Select("SELECT COUNT(*) > 0 FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    boolean existsByCommentAndUser(@Param("commentId") Long commentId, @Param("userId") Long userId);

    @Insert("INSERT INTO comment_like (comment_id, user_id, create_time) VALUES (#{commentId}, #{userId}, NOW())")
    int insertLike(@Param("commentId") Long commentId, @Param("userId") Long userId);

    @Delete("DELETE FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    int deleteLike(@Param("commentId") Long commentId, @Param("userId") Long userId);
}
