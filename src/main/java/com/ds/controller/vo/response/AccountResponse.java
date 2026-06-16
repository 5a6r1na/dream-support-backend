package com.ds.controller.vo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Account row as the frontend table expects it. Field names follow the
 * existing UI convention:
 *   userLoginId — login username (user_account.username)
 *   username    — display name   (user_account.full_name)
 *   roleId      — FK to permission_group
 *   roleName    — permission_group.name (denormalised for table rendering)
 *   password    — always returned as a placeholder mask; never the hash
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {

    @JsonProperty("userId")
    private Long userId;

    @JsonProperty("userLoginId")
    private String userLoginId;

    @JsonProperty("username")
    private String username;

    @JsonProperty("email")
    private String email;

    @JsonProperty("password")
    private String password;

    @JsonProperty("roleId")
    private Long roleId;

    @JsonProperty("roleName")
    private String roleName;

    /** Coarse ADMIN / WORKER classification. */
    @JsonProperty("role")
    private String role;

    /** ACTIVE / DISABLED — drives the 啟用/停用 toggle in the UI. */
    @JsonProperty("status")
    private String status;

    @JsonProperty("lastLoginAt")
    private OffsetDateTime lastLoginAt;
}
