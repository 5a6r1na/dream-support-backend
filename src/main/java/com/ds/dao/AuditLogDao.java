package com.ds.dao;

import com.ds.dao.entity.AuditLogEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AuditLogDao {

    @Insert("""
            INSERT INTO audit_log (
                actor_user_id, actor_username,
                action, target_type, target_id, target_label, payload
            ) VALUES (
                #{a.actorUserId}, #{a.actorUsername},
                #{a.action}, #{a.targetType}, #{a.targetId}, #{a.targetLabel}, #{a.payload}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "a.id")
    void insert(@Param("a") AuditLogEntity row);

    /** Most-recent first, capped to {@code limit} rows. */
    @Select("""
            SELECT id, actor_user_id, actor_username, action,
                   target_type, target_id, target_label, payload, created_at
              FROM audit_log
             ORDER BY created_at DESC, id DESC
             LIMIT #{limit}
            """)
    List<AuditLogEntity> recent(@Param("limit") int limit);
}
