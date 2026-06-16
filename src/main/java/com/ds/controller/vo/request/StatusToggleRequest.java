package com.ds.controller.vo.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Payload for /api/system/account/toggleAccountStatus. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusToggleRequest {
    private Long userId;
    /** Optional. If null, the backend flips between ACTIVE ↔ DISABLED. */
    private String status;
}
