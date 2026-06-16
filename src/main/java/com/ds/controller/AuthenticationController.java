package com.ds.controller;

import com.ds.controller.vo.request.AuthenticationRequest;
import com.ds.controller.vo.response.ApiBaseResponse;
import com.ds.controller.vo.response.AuthenticationResponse;
import com.ds.dao.entity.UserAccountEntity;
import com.ds.enums.SystemMsgCode;
import com.ds.security.MyUserDetailsService;
import com.ds.service.PermissionGroupService;
import com.ds.utils.JwtUtil;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication endpoints.
 *
 * /api/auth/login   — verify username + password, issue a JWT.
 * /api/auth/logout  — stateless acknowledgement; the client discards the token.
 *
 * The JWT carries the username as subject and the role as a custom claim.
 * Verifying / parsing the token on subsequent requests is done by
 * {@link com.ds.security.JwtRequestFilter}.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private MyUserDetailsService myUserDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PermissionGroupService permissionGroupService;

    @PostMapping("/login")
    public ApiBaseResponse<AuthenticationResponse> login(@Valid @RequestBody AuthenticationRequest req) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
            );
        } catch (BadCredentialsException e) {
            log.info("Login failed for username='{}': bad credentials", req.getUsername());
            return new ApiBaseResponse<>(HttpStatus.UNAUTHORIZED, SystemMsgCode.E01010,
                    "帳號或密碼錯誤", null);
        } catch (DisabledException e) {
            log.info("Login failed for username='{}': account disabled", req.getUsername());
            return new ApiBaseResponse<>(HttpStatus.FORBIDDEN, SystemMsgCode.E01010,
                    "帳號已停用", null);
        } catch (Exception e) {
            log.warn("Login failed for username='{}': {}", req.getUsername(), e.getMessage());
            return new ApiBaseResponse<>(HttpStatus.UNAUTHORIZED, SystemMsgCode.E01010,
                    "登入失敗", null);
        }

        UserDetails userDetails = myUserDetailsService.loadUserByUsername(req.getUsername());
        UserAccountEntity row = myUserDetailsService.findEntityByUsername(req.getUsername());

        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", row.getId());
        claims.put("role", row.getRole());
        String token = jwtUtil.generateToken(userDetails, claims);

        myUserDetailsService.touchLastLogin(row.getId(), row.getUsername());

        AuthenticationResponse body = AuthenticationResponse.builder()
                .token(token)
                .userId(row.getId())
                .username(row.getUsername())
                .fullName(row.getFullName())
                .role(row.getRole())
                .roleId(row.getPermissionGroupId())
                .roleName(row.getPermissionGroupName())
                .permissions(permissionGroupService.permissionsForGroup(row.getPermissionGroupId()))
                .expiresIn(jwtUtil.getExpirationSeconds())
                .build();

        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.SUCCESS, "登入成功", body);
    }

    /**
     * Stateless logout. We don't maintain a server-side token blacklist; the
     * client is expected to drop the token. This endpoint exists so the
     * frontend has something concrete to call (and so we can add audit / token
     * revocation later without changing the API surface).
     */
    @PostMapping("/logout")
    public ApiBaseResponse<Void> logout() {
        return new ApiBaseResponse<>(HttpStatus.OK, SystemMsgCode.SUCCESS, "登出成功", null);
    }
}
