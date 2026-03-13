package com.embedded.smartlocker.modules.auth.service.impl;

import com.embedded.smartlocker.core.common.ErrorCode;
import com.embedded.smartlocker.core.exception.CustomException;
import com.embedded.smartlocker.modules.auth.client.KeycloakClient;
import com.embedded.smartlocker.modules.auth.dto.request.LoginRequest;
import com.embedded.smartlocker.modules.auth.dto.request.LogoutRequest;
import com.embedded.smartlocker.modules.auth.dto.request.RegisterRequest;
import com.embedded.smartlocker.modules.auth.dto.response.AuthResponse;
import com.embedded.smartlocker.modules.auth.dto.response.TokenResponse;
import com.embedded.smartlocker.modules.auth.service.AuthService;
import com.embedded.smartlocker.modules.user.entity.User;
import com.embedded.smartlocker.modules.user.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import jakarta.annotation.PostConstruct;
import jakarta.ws.rs.core.Response;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthServiceImpl implements AuthService {

  KeycloakClient keycloakClient;
  UserRepository userRepository;
  ObjectMapper objectMapper;

  @Value("${keycloak.domain}") @NonFinal String domain;
  @Value("${keycloak.realm}") @NonFinal String realm;
  @Value("${keycloak.client-id}") @NonFinal String clientId;
  @Value("${keycloak.client-secret:}") @NonFinal String clientSecret;
  @Value("${keycloak.admin.username}") @NonFinal String adminUser;
  @Value("${keycloak.admin.password}") @NonFinal String adminPass;

  @NonFinal Keycloak keycloakAdmin;

  @PostConstruct
  public void init() {
    this.keycloakAdmin = KeycloakBuilder.builder()
            .serverUrl(domain)
            .realm("master")
            .clientId("admin-cli")
            .username(adminUser)
            .password(adminPass)
            .build();
  }

  /**
   * 1. ĐĂNG KÝ (REGISTER) - BẢN FIX CUỐI CÙNG CHO KEYCLOAK
   */
  @Override
  @Transactional
  public void register(RegisterRequest request) {
    if (userRepository.existsByUsername(request.username())) {
      throw new CustomException(ErrorCode.USER_EXISTED);
    }

    // BƯỚC 1: TẠO USER SẠCH (KHÔNG KÈM PASSWORD)
    UserRepresentation kcUser = new UserRepresentation();
    kcUser.setUsername(request.username());
    kcUser.setEmail(request.email());
    kcUser.setFirstName(request.fullName());
    kcUser.setEnabled(true);
    kcUser.setEmailVerified(true); // Ép đã xác thực Email
    kcUser.setRequiredActions(Collections.emptyList()); // Ép KHÔNG CÓ hành động bắt buộc nào (Clear Required Actions)

    Response response = keycloakAdmin.realm(realm).users().create(kcUser);
    int status = response.getStatus();

    if (status == 409) {
      log.warn("Keycloak reported user {} already exists (409)", request.username());
      throw new CustomException(ErrorCode.UNCATEGORIZED_EXCEPTION);
    } else if (status != 201) {
      log.error("Failed to create user in Keycloak. Status: {}", status);
      throw new CustomException(ErrorCode.UNCATEGORIZED_EXCEPTION);
    }

    // Lấy Keycloak ID của User vừa tạo
    String keycloakId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");

    // BƯỚC 2: ÉP RESET PASSWORD (Set mật khẩu vĩnh viễn)
    CredentialRepresentation cred = new CredentialRepresentation();
    cred.setType(CredentialRepresentation.PASSWORD);
    cred.setValue(request.password());
    cred.setTemporary(false); // Bắt buộc false để không bắt đổi pass lần đầu

    // Gọi hàm reset password trực tiếp cho cái ID vừa tạo
    keycloakAdmin.realm(realm).users().get(keycloakId).resetPassword(cred);
    log.info("Successfully set permanent password for user: {}", request.username());

    // BƯỚC 3: LƯU VÀO DATABASE LOCAL
    User localUser = User.builder()
            .id(keycloakId)
            .username(request.username())
            .email(request.email())
            .fullName(request.fullName())
            .trustScore(100)
            .isDeleted(false)
            .build();

    userRepository.save(localUser);
    log.info("Successfully registered user: {} with ID: {}", request.username(), keycloakId);
  }

  /**
   * 2. ĐĂNG NHẬP (LOGIN)
   */
  @Override
  public AuthResponse login(LoginRequest request) {
    // Tự tạo một Map chứa dữ liệu
    Map<String, String> formMap = new HashMap<>();
    formMap.put("grant_type", "password");
    formMap.put("client_id", clientId);
    if (clientSecret != null && !clientSecret.trim().isEmpty()) {
      formMap.put("client_secret", clientSecret);
    }
    formMap.put("username", request.username());
    formMap.put("password", request.password());

    // Chuyển Map thành String URL Encoded
    String formDataString = toFormDataString(formMap);

    try {
      // Ném cái String thuần khiết này sang Keycloak
      TokenResponse tokenResponse = keycloakClient.getToken(realm, formDataString);

      String payload = new String(Base64.getUrlDecoder().decode(tokenResponse.accessToken().split("\\.")[1]));
      JsonNode jwtData = objectMapper.readTree(payload);
      String keycloakId = jwtData.get("sub").asText();

      User user = syncUserToLocalDb(keycloakId, jwtData, request.username());

      return AuthResponse.builder()
              .accessToken(tokenResponse.accessToken())
              .refreshToken(tokenResponse.refreshToken())
              .userProfile(user)
              .build();

    } catch (FeignException e) {
      log.error("KEYCLOAK TỪ CHỐI LOGIN. HTTP Status: {}, Body: {}", e.status(), e.contentUTF8());
      throw new CustomException(ErrorCode.UNAUTHENTICATED);
    } catch (Exception e) {
      log.error("Lỗi hệ thống khi Login", e);
      throw new CustomException(ErrorCode.UNCATEGORIZED_EXCEPTION);
    }
  }

  /**
   * 3. ĐĂNG XUẤT (LOGOUT)
   */
  @Override
  public void logout(LogoutRequest request) {
    Map<String, String> formMap = new HashMap<>();
    formMap.put("client_id", clientId);
    if (clientSecret != null && !clientSecret.trim().isEmpty()) {
      formMap.put("client_secret", clientSecret);
    }
    formMap.put("refresh_token", request.refreshToken());

    String formDataString = toFormDataString(formMap);

    try {
      keycloakClient.logout(realm, formDataString);
      log.info("User successfully logged out from Keycloak");
    } catch (FeignException e) {
      log.error("Lỗi khi Logout Keycloak: {}", e.contentUTF8());
    } catch (Exception e) {
      log.error("Logout failed", e);
    }
  }

  private User syncUserToLocalDb(String keycloakId, JsonNode jwtData, String fallbackUsername) {
    return userRepository.findById(keycloakId).orElseGet(() -> {
      log.info("Syncing new user from Keycloak to Local DB: {}", fallbackUsername);
      return userRepository.save(User.builder()
              .id(keycloakId)
              .username(jwtData.has("preferred_username") ? jwtData.get("preferred_username").asText() : fallbackUsername)
              .email(jwtData.has("email") ? jwtData.get("email").asText() : null)
              .fullName(jwtData.has("name") ? jwtData.get("name").asText() : null)
              .isDeleted(false)
              .trustScore(100)
              .build());
    });
  }

  /**
   * HÀM "MA THUẬT": Biến Map thành chuỗi key=value&key2=value2 chuẩn HTTP Form
   */
  private String toFormDataString(Map<String, String> data) {
    return data.entrySet().stream()
            .filter(entry -> entry.getValue() != null)
            .map(entry -> URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8) + "=" +
                    URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
            .collect(Collectors.joining("&"));
  }
}