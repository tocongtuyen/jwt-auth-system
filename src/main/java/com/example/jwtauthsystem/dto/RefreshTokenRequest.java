package com.example.jwtauthsystem.dto;

public record RefreshTokenRequest(String refreshToken, String deviceId) {}
