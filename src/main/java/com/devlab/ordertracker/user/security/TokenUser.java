package com.devlab.ordertracker.user.security;

import java.time.Instant;

import com.devlab.ordertracker.user.domain.Role;

record TokenUser(Long id, Role role, Instant expiresAt) {
}
