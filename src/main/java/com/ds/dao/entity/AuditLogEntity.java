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
 * One row in audit_log. Written by AuditService whenever an admin mutates
 * account or permission data. Rows are append-only — never updated or deleted.
 */
@Entity
@Table(name = "audit_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AuditLogEntity {

    @Id
    private Long id;

    private Long actorUserId;
    private String actorUsername;

    /** e.g. ACCOUNT_CREATE, ACCOUNT_UPDATE, ACCOUNT_DELETE, ACCOUNT_STATUS_TOGGLE,
     *       PERMISSION_GROUP_CREATE / UPDATE / DELETE */
    private String action;

    /** USER or PERMISSION_GROUP. */
    private String targetType;

    private Long targetId;
    private String targetLabel;

    /** Optional JSON blob with extra context. */
    private String payload;

    private OffsetDateTime createdAt;
}
