package com.devlab.ordertracker.user.security;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.jwt")
record JwtProperties(String secret, Duration expiration) {
}
