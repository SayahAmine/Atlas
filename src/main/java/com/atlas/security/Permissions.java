package com.atlas.security;

import com.atlas.User.domain.Role;

import java.util.List;
import java.util.Map;
import java.util.Set;


public final class Permissions {

    private Permissions() {}

    // Products / Categories - open to everyone who can sign in (matches
    // hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER','CASHIER','GUEST') read access)
    public static final String PRODUCT_VIEW = "PRODUCT_VIEW";
    public static final String CATEGORY_VIEW = "CATEGORY_VIEW";

    // Products / Categories management - matches hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER')
    public static final String PRODUCT_MANAGE = "PRODUCT_MANAGE";
    public static final String CATEGORY_MANAGE = "CATEGORY_MANAGE";

    // Suppliers - matches hasAnyRole('SUPER_ADMIN','ADMIN','INVENTORY_MANAGER') for both read + write
    public static final String SUPPLIER_VIEW = "SUPPLIER_VIEW";
    public static final String SUPPLIER_MANAGE = "SUPPLIER_MANAGE";

    // Users - matches hasAnyRole('SUPER_ADMIN','ADMIN')
    public static final String USER_VIEW = "USER_VIEW";
    public static final String USER_MANAGE = "USER_MANAGE";

    // Changing a user's role - matches hasRole('SUPER_ADMIN') only
    public static final String USER_ROLE_MANAGE = "USER_ROLE_MANAGE";

    private static final Map<Role, Set<String>> BY_ROLE = Map.of(
            Role.SUPER_ADMIN, Set.of(
                    PRODUCT_VIEW, PRODUCT_MANAGE,
                    CATEGORY_VIEW, CATEGORY_MANAGE,
                    SUPPLIER_VIEW, SUPPLIER_MANAGE,
                    USER_VIEW, USER_MANAGE, USER_ROLE_MANAGE
            ),
            Role.ADMIN, Set.of(
                    PRODUCT_VIEW, PRODUCT_MANAGE,
                    CATEGORY_VIEW, CATEGORY_MANAGE,
                    SUPPLIER_VIEW, SUPPLIER_MANAGE,
                    USER_VIEW, USER_MANAGE
            ),
            Role.INVENTORY_MANAGER, Set.of(
                    PRODUCT_VIEW, PRODUCT_MANAGE,
                    CATEGORY_VIEW, CATEGORY_MANAGE,
                    SUPPLIER_VIEW, SUPPLIER_MANAGE
            ),
            Role.CASHIER, Set.of(
                    PRODUCT_VIEW,
                    CATEGORY_VIEW
            ),
            Role.GUEST, Set.of(
                    PRODUCT_VIEW,
                    CATEGORY_VIEW
            )
    );

    public static List<String> forRole(Role role) {
        return List.copyOf(BY_ROLE.getOrDefault(role, Set.of()));
    }
}