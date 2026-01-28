package com.example.jwtauthsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDto(Long id, Long userId, BigDecimal totalAmount, String status, LocalDateTime createdAt) {}

