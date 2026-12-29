package com.devlab.ordertracker.common;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Brauzerdən API-yə və WebSocket-ə müraciət edə bilən saytlar. Hər ikisi eyni siyahıdan istifadə edir.
 */
@ConfigurationProperties("app.web")
public record WebProperties(List<String> allowedOrigins) {
}
