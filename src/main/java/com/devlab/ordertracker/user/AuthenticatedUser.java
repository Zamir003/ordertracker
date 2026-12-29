package com.devlab.ordertracker.user;

import java.time.Instant;

/**
 * Token-in sahibi və token-in bitmə vaxtı.
 */
public record AuthenticatedUser(Long id, boolean admin, Instant expiresAt) {
}
