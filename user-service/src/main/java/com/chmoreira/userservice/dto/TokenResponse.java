package com.chmoreira.userservice.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
