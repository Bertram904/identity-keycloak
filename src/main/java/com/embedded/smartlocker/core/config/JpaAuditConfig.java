package com.embedded.smartlocker.core.config;

import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditConfig {

  @Bean
  public AuditorAware<String> auditorProvider() {
    return () -> {
      // get user infor who call API from security context
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

      if (authentication == null
          || !authentication.isAuthenticated()
          || authentication.getPrincipal().equals("anonymousUser")) {
        return Optional.of("SYSTEM");
      }

      // get user id from KeyCloak
      if (authentication.getPrincipal() instanceof Jwt jwt) {
        return Optional.of(jwt.getSubject());
      }

      return Optional.of(authentication.getName());
    };
  }
}
