package com.enset.expedition.aspects;

public class SecurityContext {
    private static final ThreadLocal<String> ROLE_COURANT = ThreadLocal.withInitial(() -> "CLIENT");

    public static void setRole(String role) {
        ROLE_COURANT.set(role);
    }

    public static String getRole() {
        return ROLE_COURANT.get();
    }
}