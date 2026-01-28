package com.example.jwtauthsystem.service;

import com.example.jwtauthsystem.entity.Inventory;
import com.example.jwtauthsystem.entity.Order;
import com.example.jwtauthsystem.repository.InventoryRepository;
import com.example.jwtauthsystem.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public Order createOrder(Long userId, String productId, Integer quantity, BigDecimal totalAmount) {
        logger.info("Creating order for userId: {}, productId: {}, quantity: {}", userId, productId, quantity);

        // Step 1: Update Inventory (must be transactional)
        Inventory inventory = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (inventory.getQuantity() < quantity) {
            logger.warn("Insufficient inventory for productId: {}, available: {}, requested: {}", productId, inventory.getQuantity(), quantity);
            throw new RuntimeException("Insufficient inventory");
        }

        inventory.setQuantity(inventory.getQuantity() - quantity);
        inventoryRepository.save(inventory);

        // Step 2: Create Order (must be transactional)
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus("CONFIRMED");
        Order savedOrder = orderRepository.save(order);

        logger.info("Order created successfully, orderId: {}", savedOrder.getId());

        // Step 3: Write Audit Log (NOT transactional - async)
        auditLogService.logAuditEvent(
                "user:" + userId,
                "CREATE_ORDER",
                "order:" + savedOrder.getId(),
                "SUCCESS",
                "system", // IP not available here
                "Product: " + productId + ", Quantity: " + quantity
        );

        // Step 4: Send Email (async)
        emailService.sendEmail("user@example.com", "Order Confirmation", "Your order " + savedOrder.getId() + " has been created.");

        return savedOrder;
    }

    // Compensation method for rollback (if needed)
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus("CANCELLED");
        orderRepository.save(order);

        // Note: Inventory rollback would need additional logic (e.g., store original quantity)
        // For simplicity, assume manual compensation or event-driven
    }

    // Pagination methods
    public List<Order> getOrders(LocalDateTime cursor, Pageable pageable) {
        if (cursor == null) {
            // First page
            return orderRepository.findAllByOrderByCreatedAtDesc(pageable).getContent();
        } else {
            return orderRepository.findOrdersBeforeCursor(cursor, pageable);
        }
    }

    public List<Order> getOrdersByUser(Long userId, LocalDateTime cursor, Pageable pageable) {
        if (cursor == null) {
            // First page - need to implement first page query
            return orderRepository.findByUserId(userId).stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .limit(pageable.getPageSize())
                    .collect(Collectors.toList());
        } else {
            return orderRepository.findOrdersByUserBeforeCursor(userId, cursor, pageable);
        }
    }

    public Page<Order> getOrdersPage(Pageable pageable) {
        return orderRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
}