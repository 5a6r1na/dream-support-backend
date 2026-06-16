package com.ds.service;

import com.ds.controller.vo.response.ApiBaseResponse;
import com.ds.controller.vo.response.PermissionGroupResponse;
import com.ds.dao.PermissionGroupDao;
import com.ds.dao.UserAccountDao;
import com.ds.dao.entity.PermissionGroupEntity;
import com.ds.enums.SystemMsgCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for permission_group rows. Keeps responses in the field shape
 * the frontend expects ({roleId, roleName, permission: [...]}).
 */
@Service
public class PermissionGroupService {

    private static final Logger log = LoggerFactory.getLogger(PermissionGroupService.class);

    /**
     * The set of permission tokens the application understands. Exposed via
     * /getPermissionList so the UI can populate its multi-select. Adding a new
     * page? Append its READ / WRITE / DELETE tokens here.
     */
    public static final List<String> ALL_PERMISSIONS = List.of(
            "CASE_MANAGEMENT_READ",
            "CASE_MANAGEMENT_WRITE",
            "CASE_MANAGEMENT_DELETE",
            "SPONSOR_MANAGEMENT_READ",
            "SPONSOR_MANAGEMENT_WRITE",
            "SPONSOR_MANAGEMENT_DELETE",
            "ACCOUNT_MANAGEMENT_READ",
            "ACCOUNT_MANAGEMENT_WRITE",
            "ACCOUNT_MANAGEMENT_DELETE"
    );

    @Autowired private PermissionGroupDao groupDao;
    @Autowired private UserAccountDao userDao;
    @Autowired private AuditService auditService;

    public ApiBaseResponse<List<PermissionGroupResponse>> queryGroups() {
        List<PermissionGroupResponse> out = groupDao.findAllActive().stream()
                .map(PermissionGroupService::toResponse)
                .collect(Collectors.toList());
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.SUCCESS, "查詢成功", out);
    }

    public ApiBaseResponse<List<String>> listAllPermissions() {
        // Frontend's getPermissionList expects { data: { permission: [...] } }.
        // We return the list directly here; controller wraps it appropriately.
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.SUCCESS, "查詢成功", ALL_PERMISSIONS);
    }

    public ApiBaseResponse<PermissionGroupResponse> create(String name,
                                                           List<String> permissions,
                                                           String actingUser) {
        if (name == null || name.isBlank()) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00102, "群組名稱不可空白", null);
        }
        if (groupDao.findByName(name) != null) {
            return new ApiBaseResponse<>(HttpStatus.CONFLICT, SystemMsgCode.E01011, "群組名稱已存在", null);
        }
        PermissionGroupEntity row = PermissionGroupEntity.builder()
                .name(name)
                .description(null)
                .permissions(joinPermissions(permissions))
                .status("ACTIVE")
                .build();
        groupDao.insert(row, actingUser);
        auditService.record(actingUser, "PERMISSION_GROUP_CREATE", "PERMISSION_GROUP",
                row.getId(), row.getName(),
                String.format("{\"permissions\":\"%s\"}", row.getPermissions()));
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.S01010, "新增成功", toResponse(row));
    }

    public ApiBaseResponse<PermissionGroupResponse> update(Long roleId,
                                                           String name,
                                                           List<String> permissions,
                                                           String actingUser) {
        PermissionGroupEntity existing = groupDao.findById(roleId);
        if (existing == null) {
            return new ApiBaseResponse<>(HttpStatus.NOT_FOUND, SystemMsgCode.E01031, "群組不存在", null);
        }
        existing.setName(name == null ? existing.getName() : name);
        if (permissions != null) {
            existing.setPermissions(joinPermissions(permissions));
        }
        groupDao.update(existing, actingUser);
        auditService.record(actingUser, "PERMISSION_GROUP_UPDATE", "PERMISSION_GROUP",
                existing.getId(), existing.getName(),
                String.format("{\"permissions\":\"%s\"}", existing.getPermissions()));
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.S01030, "更新成功", toResponse(existing));
    }

    /**
     * Delete groups by id. Any users still pointing at a deleted group are
     * reassigned to {@code fallbackGroupId} first (frontend prompts the admin
     * for this).
     */
    @Transactional
    public ApiBaseResponse<Void> delete(List<Long> roleIds, String actingUser) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new ApiBaseResponse<>(HttpStatus.BAD_REQUEST, SystemMsgCode.E00102, "未指定群組", null);
        }
        for (Long id : roleIds) {
            int usersStillAssigned = groupDao.countActiveUsersInGroup(id);
            if (usersStillAssigned > 0) {
                return new ApiBaseResponse<>(HttpStatus.CONFLICT, SystemMsgCode.E01021,
                        "尚有帳號使用此權限群組,請先重新指派", null);
            }
            PermissionGroupEntity doomed = groupDao.findById(id);
            String label = doomed == null ? String.valueOf(id) : doomed.getName();
            groupDao.deleteById(id);
            log.info("Permission group {} deleted by {}", id, actingUser);
            auditService.record(actingUser, "PERMISSION_GROUP_DELETE", "PERMISSION_GROUP",
                    id, label, null);
        }
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.S01020, "刪除成功", null);
    }

    /** Convenience used by the auth path to package a user's permissions. */
    public List<String> permissionsForGroup(Long groupId) {
        if (groupId == null) return Collections.emptyList();
        PermissionGroupEntity g = groupDao.findById(groupId);
        return g == null ? Collections.emptyList() : splitPermissions(g.getPermissions());
    }

    // ---- helpers --------------------------------------------------------

    private static PermissionGroupResponse toResponse(PermissionGroupEntity row) {
        return PermissionGroupResponse.builder()
                .roleId(row.getId())
                .roleName(row.getName())
                .description(row.getDescription())
                .permission(splitPermissions(row.getPermissions()))
                .build();
    }

    private static String joinPermissions(List<String> permissions) {
        if (permissions == null || permissions.isEmpty()) return "";
        return permissions.stream()
                .filter(p -> p != null && !p.isBlank())
                .map(String::trim)
                .distinct()
                .collect(Collectors.joining(","));
    }

    private static List<String> splitPermissions(String permissions) {
        if (permissions == null || permissions.isBlank()) return new ArrayList<>();
        return Arrays.stream(permissions.split(","))
                .map(String::trim)
                .filter(p -> !p.isEmpty())
                .collect(Collectors.toList());
    }
}
