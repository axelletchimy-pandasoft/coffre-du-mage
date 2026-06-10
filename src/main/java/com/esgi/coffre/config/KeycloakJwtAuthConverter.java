package com.esgi.coffre.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * v3 — Convertit un Keycloak JWT en authentification Spring Security.
 *  - subject (sub) = identifiant du mage = mage_id en base
 *  - realm_access.roles -> ROLE_MAGE, ROLE_ADMIN
 */
@Component
public class KeycloakJwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> auths = new ArrayList<>();
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null) {
            Object roles = realmAccess.get("roles");
            if (roles instanceof List<?> list) {
                for (Object r : list) auths.add(new SimpleGrantedAuthority("ROLE_" + r));
            }
        }
        return new JwtAuthenticationToken(jwt, auths, jwt.getSubject());
    }
}
