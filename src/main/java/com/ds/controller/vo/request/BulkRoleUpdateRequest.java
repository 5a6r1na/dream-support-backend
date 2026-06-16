package com.ds.controller.vo.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Payload for /api/system/account/updateAccounts. Frontend sends a bare array
 * of { userId, roleId } items, used when a permission group is being deleted
 * and existing members need re-homing.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkRoleUpdateRequest {
    private List<RoleAssignment> updates;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoleAssignment {
        private Long userId;
        private Long roleId;
    }
}
