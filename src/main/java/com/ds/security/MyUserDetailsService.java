package com.ds.security;

import com.ds.dao.PermissionGroupDao;
import com.ds.dao.UserAccountDao;
import com.ds.dao.entity.PermissionGroupEntity;
import com.ds.dao.entity.UserAccountEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Loads a {@link UserDetails} for the supplied username from the user_account
 * table.
 *
 * The resulting UserDetails carries two kinds of authorities:
 *   - ROLE_ADMIN / ROLE_WORKER — for {@code hasRole('ADMIN')} gates
 *   - CASE_MANAGEMENT_WRITE, SPONSOR_MANAGEMENT_DELETE, … — the permission
 *     tokens from the user's permission_group, used by controller-level
 *     {@code @PreAuthorize("hasAuthority('…')")} annotations.
 */
@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserAccountDao userAccountDao;

    @Autowired
    private PermissionGroupDao permissionGroupDao;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccountEntity row = userAccountDao.findByUsername(username);
        if (row == null) {
            // Avoid revealing whether the username exists. Spring's generic
            // BadCredentialsException is what the caller should see anyway.
            throw new UsernameNotFoundException("Invalid credentials");
        }
        String role = row.getRole() == null ? "WORKER" : row.getRole();

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
        for (String permission : tokensForGroup(row.getPermissionGroupId())) {
            authorities.add(new SimpleGrantedAuthority(permission));
        }

        return User.withUsername(row.getUsername())
                .password(row.getPasswordHash())
                .authorities(authorities)
                .accountLocked(false)
                .accountExpired(false)
                .credentialsExpired(false)
                .disabled(!"ACTIVE".equalsIgnoreCase(row.getStatus()))
                .build();
    }

    public UserAccountEntity findEntityByUsername(String username) {
        return userAccountDao.findByUsername(username);
    }

    public void touchLastLogin(Long id, String username) {
        userAccountDao.touchLastLogin(id, username);
    }

    private List<String> tokensForGroup(Long groupId) {
        if (groupId == null) return List.of();
        PermissionGroupEntity group = permissionGroupDao.findById(groupId);
        if (group == null || group.getPermissions() == null || group.getPermissions().isBlank()) {
            return List.of();
        }
        return Arrays.stream(group.getPermissions().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
