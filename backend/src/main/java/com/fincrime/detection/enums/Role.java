package com.fincrime.detection.enums;

/**
 * Defines the authorization roles in the system.
 * ADMIN - Full access including user management and fraud analytics.
 * USER  - Restricted access; can only manage own transactions.
 */
public enum Role {
    ROLE_ADMIN,
    ROLE_USER
}
