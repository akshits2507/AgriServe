package com.agriServe.training.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Custom principal stored in SecurityContext.
 * Holds userId from JWT claims for self-access enforcement.
 */
@Getter
@AllArgsConstructor
public class AgriServePrincipal {
    private final Long userId;
    private final String username;
    private final String role;
}
