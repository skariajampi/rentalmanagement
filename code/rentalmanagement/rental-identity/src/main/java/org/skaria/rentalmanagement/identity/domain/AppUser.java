package org.skaria.rentalmanagement.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Local identity anchor for a person who has logged in through Keycloak.
 *
 * <p>Keycloak owns authentication and roles. This row exists only so that other
 * tables can reference a stable local UUID. It stores no username, password or roles.
 * {@code displayName} and {@code email} are snapshots of the token claims taken
 * at the last login, and may be null.</p>
 *
 * <p>The table is owned by Flyway ({@code V1__identity.sql}); Hibernate runs with
 * {@code ddl-auto: validate}. Rows are written only by
 * {@link org.skaria.rentalmanagement.identity.service.AppUserProvisioningService} via an
 * atomic upsert, so this entity is effectively read-only and has no setters.</p>
 */
@Entity
@Table(name = "app_user",
        uniqueConstraints = @UniqueConstraint(name = "uq_app_user_idp",
                columnNames = {"idp_issuer", "idp_subject"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppUser {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "idp_issuer", nullable = false, updatable = false, length = 255)
    private String idpIssuer;

    @Column(name = "idp_subject", nullable = false, updatable = false, length = 255)
    private String idpSubject;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Column(name = "email", length = 320)
    private String email;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    public boolean isSystemActor() {
        return AppUserConstants.SYSTEM_ISSUER.equals(idpIssuer);
    }
}
