package com.example.jwtauthsystem.service;

import com.example.jwtauthsystem.entity.Role;
import com.example.jwtauthsystem.entity.User;
import com.example.jwtauthsystem.entity.UserPermission;
import com.example.jwtauthsystem.repository.RoleRepository;
import com.example.jwtauthsystem.repository.UserPermissionRepository;
import com.example.jwtauthsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PermissionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserPermissionRepository userPermissionRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String PERMISSIONS_CACHE_KEY = "user_permissions:";

    public Set<String> getUserPermissions(Long userId) {
        String cacheKey = PERMISSIONS_CACHE_KEY + userId;
        Set<String> cachedPermissions = (Set<String>) redisTemplate.opsForValue().get(cacheKey);

        if (cachedPermissions != null) {
            return cachedPermissions;
        }

        // Load from DB
        Set<String> permissions = loadPermissionsFromDB(userId);

        // Cache for 1 hour
        redisTemplate.opsForValue().set(cacheKey, permissions, 1, TimeUnit.HOURS);

        return permissions;
    }

    private Set<String> loadPermissionsFromDB(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Set<String> permissions = new HashSet<>();

        // Add role-based permissions
        for (String roleName : user.getRoles()) {
            Role role = roleRepository.findByName(roleName).orElse(null);
            if (role != null) {
                permissions.addAll(role.getPermissions());
            }
        }

        // Add user-specific permissions
        List<UserPermission> userPermissions = userPermissionRepository.findByUserId(userId);
        permissions.addAll(userPermissions.stream()
                .map(UserPermission::getPermission)
                .collect(Collectors.toSet()));

        return permissions;
    }

    public boolean hasPermission(Long userId, String permission) {
        return getUserPermissions(userId).contains(permission);
    }

    public void invalidateUserPermissions(Long userId) {
        String cacheKey = PERMISSIONS_CACHE_KEY + userId;
        redisTemplate.delete(cacheKey);
    }

    // Methods to manage permissions (for admin)
    public void grantRoleToUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.getRoles().add(roleName);
        userRepository.save(user);
        invalidateUserPermissions(userId);
    }

    public void revokeRoleFromUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.getRoles().remove(roleName);
        userRepository.save(user);
        invalidateUserPermissions(userId);
    }

    public void grantPermissionToUser(Long userId, String permission) {
        UserPermission userPermission = new UserPermission();
        userPermission.setUserId(userId);
        userPermission.setPermission(permission);
        userPermissionRepository.save(userPermission);
        invalidateUserPermissions(userId);
    }

    public Long getUserIdByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}