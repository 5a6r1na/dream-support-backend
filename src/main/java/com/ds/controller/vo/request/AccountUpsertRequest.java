package com.ds.controller.vo.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload for createAccount.
 *
 * Field naming mirrors what AccountDetail.vue sends:
 *   userLoginId — the login id (becomes user_account.username)
 *   username    — display name (becomes user_account.full_name)
 *   roleId      — permission_group_id
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountUpsertRequest {
    private String userLoginId;
    private String username;
    private String email;
    private String password;
    private Long roleId;
}
