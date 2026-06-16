package com.ds.dao;

import com.ds.dao.entity.PermissionGroupEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface PermissionGroupDao {

    @Select("""
            SELECT id, name, description, permissions, status
              FROM permission_group
             WHERE status = 'ACTIVE'
             ORDER BY id
            """)
    List<PermissionGroupEntity> findAllActive();

    @Select("""
            SELECT id, name, description, permissions, status
              FROM permission_group
             WHERE id = #{id}
            """)
    PermissionGroupEntity findById(@Param("id") Long id);

    @Select("""
            SELECT id, name, description, permissions, status
              FROM permission_group
             WHERE name = #{name}
            """)
    PermissionGroupEntity findByName(@Param("name") String name);

    @Insert("""
            INSERT INTO permission_group (name, description, permissions, status, create_user)
            VALUES (#{group.name}, #{group.description}, #{group.permissions}, 'ACTIVE', #{actingUser})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "group.id")
    void insert(@Param("group") PermissionGroupEntity group, @Param("actingUser") String actingUser);

    @Update("""
            UPDATE permission_group
               SET name        = #{group.name},
                   description = #{group.description},
                   permissions = #{group.permissions},
                   update_date = CURRENT_TIMESTAMP,
                   update_user = #{actingUser}
             WHERE id = #{group.id}
            """)
    int update(@Param("group") PermissionGroupEntity group, @Param("actingUser") String actingUser);

    /**
     * Hard delete. Caller is expected to have already moved all users off this
     * group (see AccountService) — the foreign key would otherwise reject the
     * delete.
     */
    @Delete("""
            DELETE FROM permission_group WHERE id = #{id}
            """)
    int deleteById(@Param("id") Long id);

    @Select("""
            SELECT COUNT(*) FROM user_account WHERE permission_group_id = #{id} AND status = 'ACTIVE'
            """)
    int countActiveUsersInGroup(@Param("id") Long id);
}
