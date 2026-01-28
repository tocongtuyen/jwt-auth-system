package com.example.jwtauthsystem.repository;

import com.example.jwtauthsystem.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(Long userId);

    // Offset pagination (for small datasets or admin)
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // Cursor pagination (recommended for large datasets)
    @Query("SELECT o FROM Order o WHERE o.createdAt < :cursor ORDER BY o.createdAt DESC")
    List<Order> findOrdersBeforeCursor(@Param("cursor") LocalDateTime cursor, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.userId = :userId AND o.createdAt < :cursor ORDER BY o.createdAt DESC")
    List<Order> findOrdersByUserBeforeCursor(@Param("userId") Long userId, @Param("cursor") LocalDateTime cursor, Pageable pageable);
}