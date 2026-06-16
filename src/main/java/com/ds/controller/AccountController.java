package com.ds.controller;

import com.ds.controller.vo.request.AccountUpdateRequest;
import com.ds.controller.vo.request.AccountUpsertRequest;
import com.ds.controller.vo.request.BulkRoleUpdateRequest;
import com.ds.controller.vo.request.DeleteAccountRequest;
import com.ds.controller.vo.request.PermissionGroupRequest;
import com.ds.controller.vo.request.StatusToggleRequest;
import com.ds.controller.vo.response.AccountResponse;
import com.ds.controller.vo.response.ApiBaseResponse;
import com.ds.controller.vo.response.ApiBaseRespBody;
import com.ds.controller.vo.response.AuditLogResponse;
import com.ds.controller.vo.response.PermissionGroupResponse;
import com.ds.dao.entity.AuditLogEntity;
import com.ds.enums.SystemMsgCode;
import com.ds.service.AccountService;
import com.ds.service.AuditService;
import com.ds.service.PermissionGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Account and permission-group management.
 *
 * Every endpoint here is admin-only. The path prefix is /api/system/account
 * to match the frontend's existing apiSwitch keys; both account- and
 * permission-group-related URLs live under the same prefix.
 */
@RestController
@RequestMapping("/api/system/account")
@PreAuthorize("hasRole('ADMIN')")
public class AccountController {

    @Autowired private AccountService accountService;
    @Autowired private PermissionGroupService permissionGroupService;
    @Autowired private AuditService auditService;

    // -------- Accounts ---------------------------------------------------

    @PostMapping("/queryAccounts")
    public ApiBaseResponse<List<AccountResponse>> queryAccounts(@RequestBody(required = false) Map<String, Object> ignored) {
        return accountService.queryAccounts();
    }

    @PostMapping("/createAccount")
    public ApiBaseResponse<AccountResponse> createAccount(@RequestBody AccountUpsertRequest req) {
        return accountService.create(req, actingUsername());
    }

    @PostMapping("/updateAccount")
    public ApiBaseResponse<AccountResponse> updateAccount(@RequestBody AccountUpdateRequest req) {
        return accountService.update(req, actingUsername());
    }

    @PostMapping("/updateAccounts")
    public ApiBaseResponse<Void> updateAccounts(@RequestBody List<BulkRoleUpdateRequest.RoleAssignment> updates) {
        BulkRoleUpdateRequest wrapper = new BulkRoleUpdateRequest(updates);
        return accountService.bulkUpdateRoles(wrapper, actingUsername());
    }

    @PostMapping("/deleteAccount")
    public ApiBaseResponse<Void> deleteAccount(@RequestBody List<DeleteAccountRequest.Item> items) {
        return accountService.delete(items, actingUsername());
    }

    @PostMapping("/toggleAccountStatus")
    public ApiBaseResponse<AccountResponse> toggleAccountStatus(@RequestBody StatusToggleRequest req) {
        return accountService.toggleStatus(req.getUserId(), req.getStatus(), actingUsername());
    }

    // -------- Audit log -------------------------------------------------

    @PostMapping("/queryAuditLog")
    public ApiBaseResponse<List<AuditLogResponse>> queryAuditLog(@RequestBody(required = false) Map<String, Object> body) {
        int limit = 100;
        if (body != null && body.get("limit") instanceof Number n) {
            limit = n.intValue();
        }
        List<AuditLogResponse> out = auditService.recent(limit).stream()
                .map(AccountController::toAuditResponse)
                .toList();
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.SUCCESS, "查詢成功", out);
    }

    private static AuditLogResponse toAuditResponse(AuditLogEntity row) {
        return AuditLogResponse.builder()
                .id(row.getId())
                .actorUsername(row.getActorUsername())
                .action(row.getAction())
                .targetType(row.getTargetType())
                .targetId(row.getTargetId())
                .targetLabel(row.getTargetLabel())
                .payload(row.getPayload())
                .createdAt(row.getCreatedAt())
                .build();
    }

    // -------- Permission groups -----------------------------------------

    @PostMapping("/queryPermissionGroups")
    public ApiBaseResponse<List<PermissionGroupResponse>> queryPermissionGroups(@RequestBody(required = false) Map<String, Object> ignored) {
        return permissionGroupService.queryGroups();
    }

    /**
     * Same payload shape as queryPermissionGroups; exists for the frontend's
     * "give me a flat list to populate a dropdown" call.
     */
    @PostMapping("/getPermissionGroupList")
    public ApiBaseResponse<List<PermissionGroupResponse>> getPermissionGroupList(@RequestBody(required = false) Map<String, Object> ignored) {
        return permissionGroupService.queryGroups();
    }

    /**
     * Returns the catalogue of permission tokens the system knows about.
     * Frontend expects { data: { permission: [...] } } so we wrap manually.
     */
    @PostMapping("/getPermissionList")
    public ResponseEntity<ApiBaseRespBody> getPermissionList(@RequestBody(required = false) Map<String, Object> ignored) {
        Map<String, Object> body = new HashMap<>();
        body.put("permission", PermissionGroupService.ALL_PERMISSIONS);
        return ResponseEntity.ok(ApiBaseRespBody.builder()
                .code(SystemMsgCode.SUCCESS)
                .message("查詢成功")
                .data(body)
                .build());
    }

    @PostMapping("/createPermissionGroup")
    public ApiBaseResponse<PermissionGroupResponse> createPermissionGroup(@RequestBody PermissionGroupRequest req) {
        return permissionGroupService.create(req.getRoleName(), req.getPermission(), actingUsername());
    }

    @PostMapping("/updatePermissionGroup")
    public ApiBaseResponse<PermissionGroupResponse> updatePermissionGroup(@RequestBody PermissionGroupRequest req) {
        return permissionGroupService.update(req.getRoleId(), req.getRoleName(),
                req.getPermission(), actingUsername());
    }

    @PostMapping("/deletePermissionGroup")
    public ApiBaseResponse<Void> deletePermissionGroup(@RequestBody PermissionGroupRequest req) {
        List<Long> ids;
        if (req.getRoleIds() != null && !req.getRoleIds().isEmpty()) {
            ids = req.getRoleIds();
        } else if (req.getRoleId() != null) {
            ids = List.of(req.getRoleId());
        } else {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00102, "未指定群組", null);
        }
        return permissionGroupService.delete(ids, actingUsername());
    }

    // ---- helpers --------------------------------------------------------

    private static String actingUsername() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails ud) {
                return ud.getUsername();
            }
            return String.valueOf(principal);
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
