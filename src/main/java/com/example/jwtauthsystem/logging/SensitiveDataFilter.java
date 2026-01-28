package com.example.jwtauthsystem.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.turbo.TurboFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.slf4j.Marker;
import org.springframework.stereotype.Component;

@Component
public class SensitiveDataFilter extends TurboFilter {

    private static final String[] SENSITIVE_PATTERNS = {
            "password", "token", "secret", "key", "creditCard"
    };

    @Override
    public FilterReply decide(Marker marker, Logger logger, Level level, String format, Object[] params, Throwable t) {
        if (format != null) {
            for (String pattern : SENSITIVE_PATTERNS) {
                if (format.toLowerCase().contains(pattern)) {
                    return FilterReply.DENY;
                }
            }
        }
        return FilterReply.NEUTRAL;
    }
}