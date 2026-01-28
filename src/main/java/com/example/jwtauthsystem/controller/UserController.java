package com.example.jwtauthsystem.controller;

import com.example.jwtauthsystem.annotation.AuditLoggable;
import com.example.jwtauthsystem.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private PermissionService permissionService;

    @GetMapping("/users")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<String> getUsers() {
        return ResponseEntity.ok("Users list");
    }

    @PostMapping("/users")
    @PreAuthorize("hasPermission('WRITE_USER')")
    @AuditLoggable(action = "CREATE_USER")
    public ResponseEntity<String> createUser() {
        return ResponseEntity.ok("User created");
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id, Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Long userId = permissionService.getUserIdByUsername(userDetails.getUsername());

        if (!permissionService.hasPermission(userId, "DELETE_USER")) {
            return ResponseEntity.status(403).body("Forbidden");
        }

        return ResponseEntity.ok("User deleted");
    }

    // Admin endpoints
    @PostMapping("/permissions/grant-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> grantRole(@RequestParam Long userId, @RequestParam String roleName) {
        permissionService.grantRoleToUser(userId, roleName);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/permissions/revoke-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> revokeRole(@RequestParam Long userId, @RequestParam String roleName) {
        permissionService.revokeRoleFromUser(userId, roleName);
        return ResponseEntity.ok().build();
    }
}