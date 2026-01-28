package com.example.jwtauthsystem.repository;

import com.example.jwtauthsystem.entity.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {

    List<UserPermission> findByUserId(Long userId);

    @Modifying
    @Query("DELETE FROM UserPermission up WHERE up.userId = :userId AND up.permission = :permission")
    void deleteByUserIdAndPermission(@Param("userId") Long userId, @Param("permission") String permission);

    @Modifying
    @Query("DELETE FROM UserPermission up WHERE up.userId = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);
}