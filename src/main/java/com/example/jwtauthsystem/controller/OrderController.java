package com.example.jwtauthsystem.controller;

import com.example.jwtauthsystem.dto.OrderDto;
import com.example.jwtauthsystem.dto.OrderPageResponse;
import com.example.jwtauthsystem.entity.Order;
import com.example.jwtauthsystem.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    @PreAuthorize("hasPermission('CREATE_ORDER')")
    public ResponseEntity<Order> createOrder(@RequestParam Long userId,
                                             @RequestParam String productId,
                                             @RequestParam Integer quantity,
                                             @RequestParam BigDecimal totalAmount) {
        Order order = orderService.createOrder(userId, productId, quantity, totalAmount);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{orderId}/cancel")
    @PreAuthorize("hasPermission('CANCEL_ORDER')")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return ResponseEntity.ok().build();
    }

    // Cursor-based pagination for scalability
    @GetMapping
    @PreAuthorize("hasPermission('READ_ORDERS')")
    public ResponseEntity<OrderPageResponse> getOrders(
            @RequestParam(required = false) LocalDateTime cursor,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long userId) {

        List<Order> orders;
        Pageable pageable = PageRequest.of(0, size);

        if (userId != null) {
            orders = orderService.getOrdersByUser(userId, cursor, pageable);
        } else {
            orders = orderService.getOrders(cursor, pageable);
        }

        List<OrderDto> orderDtos = orders.stream()
                .map(o -> new OrderDto(o.getId(), o.getUserId(), o.getTotalAmount(), o.getStatus(), o.getCreatedAt()))
                .collect(Collectors.toList());

        String nextCursor = orders.isEmpty() ? null : orders.get(orders.size() - 1).getCreatedAt().toString();
        boolean hasNext = orders.size() == size;

        OrderPageResponse response = new OrderPageResponse(orderDtos, nextCursor, hasNext);
        return ResponseEntity.ok(response);
    }

    // Offset pagination (for admin, small datasets)
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OrderDto>> getOrdersAdmin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<Order> orderPage = orderService.getOrdersPage(PageRequest.of(page, size));
        Page<OrderDto> dtoPage = orderPage.map(o -> new OrderDto(o.getId(), o.getUserId(), o.getTotalAmount(), o.getStatus(), o.getCreatedAt()));

        return ResponseEntity.ok(dtoPage);
    }
}