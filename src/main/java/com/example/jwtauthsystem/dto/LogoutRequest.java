package com.example.jwtauthsystem.dto;

public record LogoutRequest(String refreshToken, String deviceId) {}
