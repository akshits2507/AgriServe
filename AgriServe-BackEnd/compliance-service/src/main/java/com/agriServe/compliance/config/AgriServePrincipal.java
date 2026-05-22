package com.agriServe.compliance.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Custom principal stored in the SecurityContext after JWT validation.
 * Carries userId and role for role-enforcement and self-access checks.
 */
@Getter
@AllArgsConstructor
public class AgriServePrincipal {
    private final Long userId;
    private final String username;
    private final String role;
}
