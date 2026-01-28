package com.example.jwtauthsystem.service;

import com.example.jwtauthsystem.dto.AuthResponse;
import com.example.jwtauthsystem.dto.LoginRequest;
import com.example.jwtauthsystem.dto.LogoutRequest;
import com.example.jwtauthsystem.dto.RefreshTokenRequest;
import com.example.jwtauthsystem.entity.RefreshToken;
import com.example.jwtauthsystem.entity.User;
import com.example.jwtauthsystem.repository.RefreshTokenRepository;
import com.example.jwtauthsystem.repository.UserRepository;
import com.example.jwtauthsystem.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        logger.info("Login attempt for username: {}", request.username());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String accessToken = jwtUtil.generateAccessToken(userDetails);
        String refreshTokenValue = jwtUtil.generateRefreshToken(userDetails);

        // Revoke existing refresh token for this device
        refreshTokenRepository.deleteByUserIdAndDeviceId(
                userRepository.findByUsername(request.username()).get().getId(),
                request.deviceId()
        );

        // Save new refresh token
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(userRepository.findByUsername(request.username()).get().getId());
        refreshToken.setToken(refreshTokenValue);
        refreshToken.setDeviceId(request.deviceId());
        refreshToken.setExpiryDate(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpiration() / 1000));
        refreshTokenRepository.save(refreshToken);

        logger.info("Login successful for username: {}", request.username());
        return new AuthResponse(accessToken, refreshTokenValue);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (storedToken.isExpired()) {
            refreshTokenRepository.delete(storedToken);
            throw new RuntimeException("Refresh token expired");
        }

        if (!storedToken.getDeviceId().equals(request.deviceId())) {
            throw new RuntimeException("Device mismatch");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(
                jwtUtil.extractUsername(request.refreshToken())
        );

        String newAccessToken = jwtUtil.generateAccessToken(userDetails);
        String newRefreshTokenValue = jwtUtil.generateRefreshToken(userDetails);

        // Update refresh token
        storedToken.setToken(newRefreshTokenValue);
        storedToken.setExpiryDate(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpiration() / 1000));
        refreshTokenRepository.save(storedToken);

        return new AuthResponse(newAccessToken, newRefreshTokenValue);
    }

    @Transactional
    public void logout(LogoutRequest request) {
        RefreshToken token = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (!token.getDeviceId().equals(request.deviceId())) {
            throw new RuntimeException("Device mismatch");
        }

        refreshTokenRepository.delete(token);
    }

    @Transactional
    public void forceLogout(Long userId) {
        refreshTokenRepository.deleteAllByUserId(userId);
    }

    // Helper method to get refresh token expiration (add to JwtUtil if needed)
    // Assuming we add this to JwtUtil
}