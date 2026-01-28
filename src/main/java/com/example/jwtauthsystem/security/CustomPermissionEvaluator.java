package com.example.jwtauthsystem.security;

import com.example.jwtauthsystem.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {

    @Autowired
    private PermissionService permissionService;

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            System.out.println("CustomPermissionEvaluator: Authentication null or not UserDetails");
            return false;
        }

        String username = userDetails.getUsername();
        System.out.println("CustomPermissionEvaluator: Checking permission '" + permission + "' for user '" + username + "'");

        try {
            Long userId = getUserIdFromUsername(username);
            boolean hasPerm = permissionService.hasPermission(userId, (String) permission);
            System.out.println("CustomPermissionEvaluator: User " + username + " has permission '" + permission + "': " + hasPerm);
            return hasPerm;
        } catch (Exception e) {
            System.out.println("CustomPermissionEvaluator: Error checking permission: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        // Not implemented for this example
        return false;
    }

    private Long getUserIdFromUsername(String username) {
        // Fetch userId from DB or cache
        // For simplicity, assume we have a method
        return permissionService.getUserIdByUsername(username); // Add to PermissionService
    }
}