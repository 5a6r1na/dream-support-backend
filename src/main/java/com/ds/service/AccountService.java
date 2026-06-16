package com.ds.service;

import com.ds.controller.vo.request.AccountUpdateRequest;
import com.ds.controller.vo.request.AccountUpsertRequest;
import com.ds.controller.vo.request.BulkRoleUpdateRequest;
import com.ds.controller.vo.request.DeleteAccountRequest;
import com.ds.controller.vo.response.AccountResponse;
import com.ds.controller.vo.response.ApiBaseResponse;
import com.ds.dao.PermissionGroupDao;
import com.ds.dao.UserAccountDao;
import com.ds.dao.entity.PermissionGroupEntity;
import com.ds.dao.entity.UserAccountEntity;
import com.ds.enums.SystemMsgCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Account CRUD. Translates between the frontend's roleId/roleName /
 * userLoginId / username naming and the user_account table's
 * permission_group_id / username / full_name columns.
 */
@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private static final String PASSWORD_MASK = "********";

    @Autowired private UserAccountDao userDao;
    @Autowired private PermissionGroupDao groupDao;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AuditService auditService;

    public ApiBaseResponse<List<AccountResponse>> queryAccounts() {
        List<AccountResponse> rows = userDao.findAllActive().stream()
                .map(AccountService::toResponse)
                .collect(Collectors.toList());
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.SUCCESS, "查詢成功", rows);
    }

    public ApiBaseResponse<AccountResponse> create(AccountUpsertRequest req, String actingUser) {
        if (req.getUserLoginId() == null || req.getUserLoginId().isBlank()) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00102, "帳號不可空白", null);
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00102, "密碼不可空白", null);
        }
        if (userDao.countByUsername(req.getUserLoginId()) > 0) {
            return new ApiBaseResponse<>(HttpStatus.CONFLICT, SystemMsgCode.E01011, "帳號已存在", null);
        }

        PermissionGroupEntity group = req.getRoleId() == null
                ? null
                : groupDao.findById(req.getRoleId());
        if (req.getRoleId() != null && group == null) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00105, "權限群組不存在", null);
        }

        UserAccountEntity row = UserAccountEntity.builder()
                .username(req.getUserLoginId())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getUsername())
                .email(req.getEmail())
                .role(deriveRole(group))
                .permissionGroupId(req.getRoleId())
                .status("ACTIVE")
                .build();
        userDao.insert(row, actingUser);
        row.setPermissionGroupName(group == null ? null : group.getName());
        log.info("Account created: id={} username={} by {}", row.getId(), row.getUsername(), actingUser);
        auditService.record(actingUser, "ACCOUNT_CREATE", "USER", row.getId(), row.getUsername(),
                String.format("{\"role\":\"%s\",\"groupId\":%s}", row.getRole(), row.getPermissionGroupId()));
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.S01010, "新增成功", toResponse(row));
    }

    public ApiBaseResponse<AccountResponse> update(AccountUpdateRequest req, String actingUser) {
        if (req.getUserId() == null) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00102, "缺少 userId", null);
        }
        UserAccountEntity existing = userDao.findById(req.getUserId());
        if (existing == null) {
            return new ApiBaseResponse<>(HttpStatus.NOT_FOUND, SystemMsgCode.E01031, "帳號不存在", null);
        }

        // Login id collision check when changing the login id.
        if (req.getNewUserLoginId() != null && !req.getNewUserLoginId().equals(existing.getUsername())) {
            if (userDao.countByUsername(req.getNewUserLoginId()) > 0) {
                return new ApiBaseResponse<>(HttpStatus.CONFLICT, SystemMsgCode.E01011, "新帳號已存在", null);
            }
        }

        PermissionGroupEntity nextGroup = req.getRoleId() == null
                ? null
                : groupDao.findById(req.getRoleId());
        if (req.getRoleId() != null && nextGroup == null) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00105, "權限群組不存在", null);
        }

        UserAccountEntity patch = UserAccountEntity.builder()
                .id(existing.getId())
                .username(req.getNewUserLoginId())               // may be null → COALESCE keeps existing
                .fullName(req.getUsername())                      // may be null
                .email(req.getEmail())                            // may be null
                .role(nextGroup == null ? null : deriveRole(nextGroup))
                .permissionGroupId(req.getRoleId())               // may be null
                .passwordHash(req.getPassword() == null || req.getPassword().isBlank()
                        ? null
                        : passwordEncoder.encode(req.getPassword()))
                .build();
        userDao.partialUpdate(patch, actingUser);
        log.info("Account updated: id={} by {}", existing.getId(), actingUser);
        auditService.record(actingUser, "ACCOUNT_UPDATE", "USER", existing.getId(),
                existing.getUsername(),
                String.format("{\"groupId\":%s,\"passwordChanged\":%s}",
                        req.getRoleId(), req.getPassword() != null && !req.getPassword().isBlank()));

        UserAccountEntity fresh = userDao.findById(existing.getId());
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.S01030, "更新成功", toResponse(fresh));
    }

    /**
     * Bulk reassignment of permission groups, used by the
     * "delete a group that still has users" flow in PermissionsDetail.vue.
     */
    public ApiBaseResponse<Void> bulkUpdateRoles(BulkRoleUpdateRequest req, String actingUser) {
        if (req == null || req.getUpdates() == null || req.getUpdates().isEmpty()) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00102, "缺少更新清單", null);
        }
        for (BulkRoleUpdateRequest.RoleAssignment a : req.getUpdates()) {
            if (a.getUserId() == null || a.getRoleId() == null) continue;
            userDao.reassignGroup(a.getUserId(), a.getRoleId(), actingUser);
        }
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.S01030, "更新成功", null);
    }

    public ApiBaseResponse<Void> delete(List<DeleteAccountRequest.Item> items, String actingUser) {
        if (items == null || items.isEmpty()) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00102, "未指定帳號", null);
        }
        for (DeleteAccountRequest.Item item : items) {
            if (item.getUserId() == null) continue;
            // Soft-delete only — leaves the user_account row intact for audit.
            userDao.softDelete(item.getUserId(), actingUser);
            log.info("Account soft-deleted: id={} by {}", item.getUserId(), actingUser);
            auditService.record(actingUser, "ACCOUNT_DELETE", "USER", item.getUserId(),
                    item.getUserLoginId(), null);
        }
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.S01020, "刪除成功", null);
    }

    /**
     * Flip a user between ACTIVE and DISABLED. DISABLED users still appear in
     * the admin list but cannot log in (the login flow filters on
     * status = 'ACTIVE' in MyUserDetailsService → UserAccountDao.findByUsername).
     */
    public ApiBaseResponse<AccountResponse> toggleStatus(Long userId, String desired, String actingUser) {
        if (userId == null) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00102, "缺少 userId", null);
        }
        UserAccountEntity existing = userDao.findById(userId);
        if (existing == null) {
            return new ApiBaseResponse<>(HttpStatus.NOT_FOUND, SystemMsgCode.E01031, "帳號不存在", null);
        }
        String next;
        if (desired != null && !desired.isBlank()) {
            String d = desired.toUpperCase();
            if (!"ACTIVE".equals(d) && !"DISABLED".equals(d)) {
                return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00105,
                        "狀態必須為 ACTIVE 或 DISABLED", null);
            }
            next = d;
        } else {
            next = "ACTIVE".equalsIgnoreCase(existing.getStatus()) ? "DISABLED" : "ACTIVE";
        }
        userDao.setStatus(userId, next, actingUser);
        auditService.record(actingUser, "ACCOUNT_STATUS_TOGGLE", "USER", userId,
                existing.getUsername(),
                String.format("{\"from\":\"%s\",\"to\":\"%s\"}", existing.getStatus(), next));
        UserAccountEntity fresh = userDao.findById(userId);
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.S01030, "狀態已更新", toResponse(fresh));
    }

    // ---- helpers --------------------------------------------------------

    /**
     * Maps a permission group to a coarse role used for backend gate
     * decisions. If the group has any ACCOUNT_MANAGEMENT_* permission, the
     * user is ADMIN; otherwise WORKER.
     */
    private static String deriveRole(PermissionGroupEntity group) {
        if (group == null || group.getPermissions() == null) return "WORKER";
        return group.getPermissions().contains("ACCOUNT_MANAGEMENT_") ? "ADMIN" : "WORKER";
    }

    private static AccountResponse toResponse(UserAccountEntity row) {
        return AccountResponse.builder()
                .userId(row.getId())
                .userLoginId(row.getUsername())
                .username(row.getFullName())
                .email(row.getEmail())
                .password(PASSWORD_MASK)
                .roleId(row.getPermissionGroupId())
                .roleName(row.getPermissionGroupName())
                .role(row.getRole())
                .status(row.getStatus())
                .lastLoginAt(row.getLastLoginAt())
                .build();
    }
}
