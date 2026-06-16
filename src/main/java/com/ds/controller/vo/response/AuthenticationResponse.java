package com.ds.controller.vo.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Body of a successful /api/auth/login response. The token is what the client
 * sends back as {@code Authorization: Bearer <token>} on subsequent requests;
 * the user-info fields let the UI render a "logged in as X" badge without an
 * extra round trip.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationResponse {

    @JsonProperty("token")
    private String token;

    @JsonProperty("userId")
    private Long userId;

    @JsonProperty("username")
    private String username;

    @JsonProperty("fullName")
    private String fullName;

    @JsonProperty("role")
    private String role;

    /** Permission group id (null if user has none assigned). */
    @JsonProperty("roleId")
    private Long roleId;

    /** Permission group name (null if user has none assigned). */
    @JsonProperty("roleName")
    private String roleName;

    /**
     * Flat list of permission tokens the user holds, e.g.
     * ["CASE_MANAGEMENT_READ", "ACCOUNT_MANAGEMENT_WRITE"]. The frontend
     * uses this directly to decide which UI elements to render.
     */
    @JsonProperty("permissions")
    private List<String> permissions;

    /** Token lifetime in seconds — useful for client-side refresh logic. */
    @JsonProperty("expiresIn")
    private long expiresIn;
}
