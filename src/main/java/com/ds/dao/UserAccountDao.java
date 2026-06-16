package com.ds.dao;

import com.ds.dao.entity.UserAccountEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserAccountDao {

    /** Lookup an ACTIVE user by username for the authentication path. */
    @Select("""
            SELECT ua.id,
                   ua.username,
                   ua.password_hash,
                   ua.full_name,
                   ua.email,
                   ua.role,
                   ua.status,
                   ua.last_login_at,
                   ua.permission_group_id,
                   pg.name AS permission_group_name
              FROM user_account ua
              LEFT JOIN permission_group pg ON ua.permission_group_id = pg.id
             WHERE ua.username = #{username}
               AND ua.status   = 'ACTIVE'
            """)
    UserAccountEntity findByUsername(@Param("username") String username);

    /** Stamp last_login_at on a successful login. */
    @Update("""
            UPDATE user_account
               SET last_login_at = CURRENT_TIMESTAMP,
                   update_date   = CURRENT_TIMESTAMP,
                   update_user   = #{username}
             WHERE id = #{id}
            """)
    void touchLastLogin(@Param("id") Long id, @Param("username") String username);

    /**
     * All non-deleted users (ACTIVE + DISABLED) with their permission group
     * name joined in. EXPIRE-status rows are excluded — soft-deleted rows
     * are not surfaced to the admin UI.
     */
    @Select("""
            SELECT ua.id,
                   ua.username,
                   ua.password_hash,
                   ua.full_name,
                   ua.email,
                   ua.role,
                   ua.status,
                   ua.last_login_at,
                   ua.permission_group_id,
                   pg.name AS permission_group_name
              FROM user_account ua
              LEFT JOIN permission_group pg ON ua.permission_group_id = pg.id
             WHERE ua.status IN ('ACTIVE', 'DISABLED')
             ORDER BY ua.id
            """)
    List<UserAccountEntity> findAllActive();

    @Select("""
            SELECT ua.id,
                   ua.username,
                   ua.password_hash,
                   ua.full_name,
                   ua.email,
                   ua.role,
                   ua.status,
                   ua.last_login_at,
                   ua.permission_group_id,
                   pg.name AS permission_group_name
              FROM user_account ua
              LEFT JOIN permission_group pg ON ua.permission_group_id = pg.id
             WHERE ua.id = #{id}
            """)
    UserAccountEntity findById(@Param("id") Long id);

    @Insert("""
            INSERT INTO user_account (
                username, password_hash, full_name, email, role,
                permission_group_id, status, create_user
            ) VALUES (
                #{u.username}, #{u.passwordHash}, #{u.fullName}, #{u.email}, #{u.role},
                #{u.permissionGroupId}, 'ACTIVE', #{actingUser}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "u.id")
    void insert(@Param("u") UserAccountEntity user, @Param("actingUser") String actingUser);

    /**
     * Partial update — null fields are NOT applied (COALESCE preserves the
     * existing value). This matches the frontend's "send only what changed"
     * payload shape.
     */
    @Update("""
            UPDATE user_account
               SET username      = COALESCE(#{u.username}, username),
                   full_name     = COALESCE(#{u.fullName}, full_name),
                   email         = COALESCE(#{u.email}, email),
                   role          = COALESCE(#{u.role}, role),
                   password_hash = COALESCE(#{u.passwordHash}, password_hash),
                   permission_group_id = COALESCE(#{u.permissionGroupId}, permission_group_id),
                   update_date   = CURRENT_TIMESTAMP,
                   update_user   = #{actingUser}
             WHERE id = #{u.id}
            """)
    int partialUpdate(@Param("u") UserAccountEntity user, @Param("actingUser") String actingUser);

    /** Soft delete (status = 'EXPIRE'). */
    @Update("""
            UPDATE user_account
               SET status      = 'EXPIRE',
                   update_date = CURRENT_TIMESTAMP,
                   update_user = #{actingUser}
             WHERE id = #{id}
            """)
    int softDelete(@Param("id") Long id, @Param("actingUser") String actingUser);

    /**
     * Explicit status setter — used by the admin toggle to flip between
     * ACTIVE and DISABLED. Distinct from softDelete (which moves the row to
     * EXPIRE and won't be reversed via the UI).
     */
    @Update("""
            UPDATE user_account
               SET status      = #{status},
                   update_date = CURRENT_TIMESTAMP,
                   update_user = #{actingUser}
             WHERE id = #{id}
            """)
    int setStatus(@Param("id") Long id,
                  @Param("status") String status,
                  @Param("actingUser") String actingUser);

    /** Used during permission-group deletion to retarget orphaned users. */
    @Update("""
            UPDATE user_account
               SET permission_group_id = #{newGroupId},
                   update_date         = CURRENT_TIMESTAMP,
                   update_user         = #{actingUser}
             WHERE id = #{userId}
            """)
    int reassignGroup(@Param("userId") Long userId,
                      @Param("newGroupId") Long newGroupId,
                      @Param("actingUser") String actingUser);

    @Select("""
            SELECT COUNT(*) FROM user_account WHERE username = #{username} AND status = 'ACTIVE'
            """)
    int countByUsername(@Param("username") String username);
}
