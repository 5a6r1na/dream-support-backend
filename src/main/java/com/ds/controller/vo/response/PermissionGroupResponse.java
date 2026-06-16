package com.ds.controller.vo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Permission group as the frontend's PermissionsDetail.vue expects it:
 *   roleId, roleName, permission (array of permission tokens).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionGroupResponse {

    @JsonProperty("roleId")
    private Long roleId;

    @JsonProperty("roleName")
    private String roleName;

    @JsonProperty("description")
    private String description;

    @JsonProperty("permission")
    private List<String> permission;
}
