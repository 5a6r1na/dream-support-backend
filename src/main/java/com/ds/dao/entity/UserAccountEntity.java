package com.ds.dao.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.OffsetDateTime;

/**
 * Row in the user_account table. Holds the authentication identity for a
 * single application user. The password column is a BCrypt hash; the plaintext
 * password never appears in this class.
 */
@Entity
@Table(name = "user_account")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserAccountEntity {

    @Id
    private Long id;

    private String username;

    private String passwordHash;

    private String fullName;

    private String email;

    /** ADMIN or WORKER. */
    private String role;

    /** ACTIVE or EXPIRE. */
    private String status;

    private OffsetDateTime lastLoginAt;

    /** FK to permission_group. Nullable for backward-compat with pre-1.0.0.31 rows. */
    private Long permissionGroupId;

    /** Populated via JOIN in queries that need it; not a real column. */
    private String permissionGroupName;
}
