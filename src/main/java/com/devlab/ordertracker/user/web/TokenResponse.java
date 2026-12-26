package com.devlab.ordertracker.user.web;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
