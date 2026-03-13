package com.embedded.smartlocker.modules.auth.service;

import com.embedded.smartlocker.modules.auth.dto.request.LoginRequest;
import com.embedded.smartlocker.modules.auth.dto.request.LogoutRequest;
import com.embedded.smartlocker.modules.auth.dto.request.RegisterRequest;
import com.embedded.smartlocker.modules.auth.dto.response.AuthResponse;

public interface AuthService {
  void register(RegisterRequest request);

  AuthResponse login(LoginRequest request);

  void logout(LogoutRequest request);
}
