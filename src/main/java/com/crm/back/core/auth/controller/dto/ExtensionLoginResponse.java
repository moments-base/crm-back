package com.crm.back.core.auth.controller.dto;

public record ExtensionLoginResponse(String accessToken, String tokenType, long expiresIn,
                                     UserResponse user) {
}
