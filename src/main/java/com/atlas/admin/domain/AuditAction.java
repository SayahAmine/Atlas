package com.atlas.admin.domain;

/**
 * Well-known action names for AuditLog.action.
 * Not an enum on the entity on purpose - storing strings lets modules
 * add new actions without a DB migration.
 */
public final class AuditAction {

    private AuditAction() { }

    // Authentication
    public static final String LOGIN          = "LOGIN";
    public static final String LOGIN_FAILED   = "LOGIN_FAILED";
    public static final String LOGOUT         = "LOGOUT";
    public static final String SESSION_EXPIRED = "SESSION_EXPIRED";

    // Generic CRUD
    public static final String CREATE = "CREATE";
    public static final String UPDATE = "UPDATE";
    public static final String DELETE = "DELETE";

    // User module
    public static final String ROLE_CHANGE    = "ROLE_CHANGE";
    public static final String PASSWORD_RESET = "PASSWORD_RESET";
    public static final String ACTIVATE       = "ACTIVATE";
    public static final String DEACTIVATE     = "DEACTIVATE";

    // Administration
    public static final String SETTING_UPDATE = "SETTING_UPDATE";
}