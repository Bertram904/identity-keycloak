package com.embedded.smartlocker.modules.auth.dto.response;

import com.embedded.smartlocker.modules.user.entity.User;
import lombok.Builder;

@Builder
public record AuthResponse(String accessToken, String refreshToken, User userProfile) {}
