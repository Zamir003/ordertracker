package com.devlab.ordertracker.user;

record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
