package com.example.jwtauthsystem.aspect;

import com.example.jwtauthsystem.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuditAspect {

    @Autowired
    private AuditLogService auditLogService;

    @Around("@annotation(com.example.jwtauthsystem.annotation.AuditLoggable) || " +
            "execution(* com.example.jwtauthsystem.controller.*.*(..))")
    public Object auditAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String username = getCurrentUsername();
        String action = getActionFromMethod(joinPoint);
        String targetResource = getTargetResource(joinPoint);
        String ipAddress = getClientIpAddress();

        Object result = null;
        String auditResult = "SUCCESS";
        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            auditResult = "FAIL";
            throw e; // Re-throw to not interfere with business logic
        } finally {
            // Log asynchronously
            auditLogService.logAuditEvent(username, action, targetResource, auditResult, ipAddress, null);
        }

        return result;
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.User user ?
               user.getUsername() : "anonymous";
    }

    private String getActionFromMethod(ProceedingJoinPoint joinPoint) {
        // Derive action from method name, e.g., "login", "createUser"
        return joinPoint.getSignature().getName().toUpperCase();
    }

    private String getTargetResource(ProceedingJoinPoint joinPoint) {
        // Extract from method args, e.g., userId from path variable
        Object[] args = joinPoint.getArgs();
        if (args.length > 0 && args[0] instanceof Long) {
            return "id:" + args[0];
        }
        return null; // Or parse from request
    }

    private String getClientIpAddress() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                return xForwardedFor.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "unknown";
    }
}