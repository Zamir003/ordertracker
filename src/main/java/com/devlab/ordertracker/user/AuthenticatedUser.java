package com.devlab.ordertracker.user;

/**
 * Token-in sahibi.
 */
public record AuthenticatedUser(Long id, boolean admin) {
}
