package com.digital.culture.mapper;

import com.digital.culture.entity.ContentAudit;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ContentAuditMapper {

    @Insert("INSERT INTO content_audit (target_type, target_id, status, auditor_id, remark, create_time) VALUES (#{targetType}, #{targetId}, #{status}, #{auditorId}, #{remark}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ContentAudit audit);

    @Select("SELECT * FROM content_audit WHERE target_type = #{targetType} AND target_id = #{targetId} ORDER BY create_time DESC")
    List<ContentAudit> selectByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Select("SELECT * FROM content_audit ORDER BY create_time DESC")
    List<ContentAudit> selectAll();
}
