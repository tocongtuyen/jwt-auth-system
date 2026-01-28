package com.example.jwtauthsystem.dto;

import java.util.List;

public record OrderPageResponse(List<OrderDto> orders, String nextCursor, boolean hasNext) {}
