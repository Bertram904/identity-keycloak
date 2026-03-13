package com.embedded.smartlocker.modules.auth.client;

import com.embedded.smartlocker.modules.auth.dto.response.TokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

// Bỏ cái configuration = FeignFormConfig.class đi
@FeignClient(name = "keycloakClient", url = "${keycloak.domain}")
public interface KeycloakClient {

  @PostMapping(value = "/realms/{realm}/protocol/openid-connect/token",
          consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
  TokenResponse getToken(
          @PathVariable("realm") String realm,
          @RequestBody String formData
  );

  @PostMapping(value = "/realms/{realm}/protocol/openid-connect/logout",
          consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
  void logout(
          @PathVariable("realm") String realm,
          @RequestBody String formData
  );
}