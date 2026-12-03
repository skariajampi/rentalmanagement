package org.skaria.rentalmanagement.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Turns Keycloak role claims into {@code ROLE_*} authorities.
 *
 * <p>Reads the configured flat claim first (recommended: a realm-role mapper that
 * emits {@code roles}). Falls back to Keycloak's default nested
 * {@code realm_access.roles} if present. Only roles listed in
 * {@link IdentityProperties#knownRoles()} are granted; the hierarchy
 * (ADMIN &gt; LANDLORD &gt; FAMILY_VIEWER) is applied later by the
 * {@code RoleHierarchy} bean, so a user needs only their highest role in Keycloak.</p>
 */
@Component
public class KeycloakRoleMapper {

    private final IdentityProperties properties;

    public KeycloakRoleMapper(IdentityProperties properties) {
        this.properties = properties;
    }

    public Set<GrantedAuthority> map(Map<String, Object> claims) {
        Set<String> raw = new LinkedHashSet<>(stringList(claims.get(properties.rolesClaim())));
        if (claims.get("realm_access") instanceof Map<?, ?> realmAccess) {
            raw.addAll(stringList(realmAccess.get("roles")));
        }

        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        for (String role : raw) {
            String normalised = role.strip().toUpperCase();
            if (properties.knownRoles().contains(normalised)) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + normalised));
            }
        }
        return authorities;
    }

    private static List<String> stringList(Object value) {
        if (value instanceof Collection<?> c) {
            return c.stream().filter(String.class::isInstance).map(String.class::cast).toList();
        }
        return List.of();
    }
}
