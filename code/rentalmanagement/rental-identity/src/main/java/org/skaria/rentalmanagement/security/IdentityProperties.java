package org.skaria.rentalmanagement.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * {@code rental.identity.*} settings.
 *
 * @param rolesClaim  top-level claim in the ID token / userinfo holding a flat list of
 *                    role names. Requires a Keycloak "User Realm Role" mapper with
 *                    "Add to ID token" and "Add to userinfo" switched on.
 * @param knownRoles  roles the application understands; anything else in the claim
 *                    (e.g. Keycloak's {@code offline_access}) is ignored.
 */
@ConfigurationProperties(prefix = "rental.identity")
public record IdentityProperties(String rolesClaim, List<String> knownRoles) {

    public IdentityProperties {
        if (rolesClaim == null || rolesClaim.isBlank()) {
            rolesClaim = "roles";
        }
        if (knownRoles == null || knownRoles.isEmpty()) {
            knownRoles = List.of("ADMIN", "LANDLORD", "FAMILY_VIEWER");
        }
        knownRoles = List.copyOf(knownRoles);
    }
}
