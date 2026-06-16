package com.ds.dao.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Row in the permission_group table. {@code permissions} is a comma-separated
 * string of permission tokens (e.g. "CASE_MANAGEMENT_READ,SPONSOR_MANAGEMENT_WRITE").
 * The service layer converts to/from List&lt;String&gt; on its way to JSON.
 */
@Entity
@Table(name = "permission_group")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PermissionGroupEntity {

    @Id
    private Long id;

    private String name;

    private String description;

    /** Comma-separated permission tokens. */
    private String permissions;

    private String status;
}
