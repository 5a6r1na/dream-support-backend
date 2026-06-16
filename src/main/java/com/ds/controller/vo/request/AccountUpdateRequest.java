package com.ds.controller.vo.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload for updateAccount. All nullable fields except userId are partial —
 * null means "leave alone", non-null means "set to this".
 *
 * (The frontend mirrors this by sending nulls for unchanged values.)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountUpdateRequest {
    private Long userId;

    /** New login id, if changing; otherwise null. */
    private String newUserLoginId;

    /** Legacy field — currently unused but accepted for backwards compatibility. */
    private String oldUserLoginId;

    /** New display name (full_name), or null. */
    private String username;

    /** New email, or null. */
    private String email;

    /** New plaintext password (will be BCrypt-hashed). null = no change. */
    private String password;

    /** New permission_group_id, or null. */
    private Long roleId;
}
