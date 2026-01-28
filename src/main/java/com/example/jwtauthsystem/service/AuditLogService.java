package com.example.jwtauthsystem.service;

import com.example.jwtauthsystem.entity.AuditLog;
import com.example.jwtauthsystem.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Async("auditExecutor")
    public void logAuditEvent(String username, String action, String targetResource,
                              String result, String ipAddress, String details) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setUsername(username);
            auditLog.setAction(action);
            auditLog.setTargetResource(targetResource);
            auditLog.setResult(result);
            auditLog.setIpAddress(ipAddress);
            auditLog.setDetails(details);

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            // Log error but do not throw - do not block main request
            logger.error("Failed to log audit event: username={}, action={}, error={}",
                         username, action, e.getMessage(), e);
        }
    }
}