package com.tradeflow.dto;

public record AuthResponse(String accessToken, String tokenType,
                           long expiresIn, TraderResponse trader) {
    @Override public String toString() { return "AuthResponse[redacted]"; }
}
