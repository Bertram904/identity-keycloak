package com.embedded.smartlocker.core.security;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {
  JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter =
      new JwtGrantedAuthoritiesConverter();

  @Override
  public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
    // 1. extract standard spring scopes
    Collection<GrantedAuthority> authorities = jwtGrantedAuthoritiesConverter.convert(jwt);

    // 2. combine standard scopes with key cloak realm roles
    Set<GrantedAuthority> customAuthorities =
        Stream.concat(
                authorities != null ? authorities.stream() : Stream.empty(),
                extractResourceRoles(jwt).stream())
            .collect(Collectors.toSet());

    // 3. return the fully populated authentication token
    return new JwtAuthenticationToken(jwt, customAuthorities, getPrincipalClaimName(jwt));
  }

  private Collection<? extends GrantedAuthority> extractResourceRoles(Jwt jwt) {
    // Keycloak typically stores realm roles inside the "realm access"
    Map<String, Object> realmAccess = jwt.getClaim("realm_access");

    if (realmAccess == null || realmAccess.isEmpty()) {
      return Set.of();
    }

    Collection<String> roles = (Collection<String>) realmAccess.get("roles");
    if (roles == null || roles.isEmpty()) {
      return Set.of();
    }

    // Spring Security requires role to have the "ROLE_" prefix
    return roles.stream()
        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
        .collect(Collectors.toSet());
  }

  private String getPrincipalClaimName(Jwt jwt) {
    // use username or email as the principal identifier (depends on KeyCloak config)
    String claimName = "preferred_username";
    return jwt.getClaim(claimName);
  }
}
