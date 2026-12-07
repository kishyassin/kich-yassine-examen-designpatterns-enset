package me.kichyassine.logistics.security;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class SecurityContext {
    private static String currentUsername;
    private static Set<Role> currentRoles = Collections.emptySet();

    private SecurityContext() {
    }

    public static void login(String username, Role... roles) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Nom utilisateur obligatoire");
        }
        currentUsername = username;
        if (roles == null || roles.length == 0) {
            currentRoles = Collections.emptySet();
        } else {
            currentRoles = EnumSet.copyOf(Arrays.asList(roles));
        }
    }

    public static void logout() {
        currentUsername = null;
        currentRoles = Collections.emptySet();
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static Set<Role> getCurrentRoles() {
        return Collections.unmodifiableSet(currentRoles);
    }

    public static void checkRoles(Role... requiredRoles) {
        if (currentUsername == null) {
            throw new SecurityException("Authentification requise");
        }
        for (Role required : requiredRoles) {
            if (currentRoles.contains(required)) {
                return;
            }
        }
        throw new SecurityException("Acces refuse pour " + currentUsername + " : role requis " + Arrays.toString(requiredRoles));
    }
}
