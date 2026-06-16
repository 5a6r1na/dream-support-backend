package com.ds.controller.vo.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Payload for permission-group create / update / delete endpoints.
 *
 *   roleId          — group id (update / delete)
 *   roleIds         — list of group ids (bulk delete)
 *   roleName, permission — group create / update
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionGroupRequest {
    private Long roleId;
    private List<Long> roleIds;
    private String roleName;
    private String description;
    private List<String> permission;
}
