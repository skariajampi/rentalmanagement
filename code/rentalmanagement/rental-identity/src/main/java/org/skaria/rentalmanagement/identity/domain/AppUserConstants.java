package org.skaria.rentalmanagement.identity.domain;

/**
 * Reserved identity values. The system actor row is seeded by Flyway V1 with
 * this issuer; Keycloak can never issue a token whose {@code iss} equals a URN,
 * so no login can ever be provisioned onto it.
 */
public final class AppUserConstants {

    public static final String SYSTEM_ISSUER = "urn:rental:system";
    public static final String SYSTEM_SUBJECT = "system";

    private AppUserConstants() {
    }
}
