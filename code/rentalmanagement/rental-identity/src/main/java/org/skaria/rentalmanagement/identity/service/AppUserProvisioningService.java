package org.skaria.rentalmanagement.identity.service;

import jakarta.persistence.EntityManager;
import org.skaria.rentalmanagement.identity.domain.AppUserConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
public class AppUserProvisioningService {

    private final EntityManager entityManager;
    private final Clock clock;
    private static final String UPSERT_SQL = """
        INSERT INTO app_user (id, idp_issuer, idp_subject, display_name, email,
                                  active, last_login_at, created_at, updated_at, version)
        VALUES (:id, :issuer, :subject, :displayName, :email,
                    TRUE, :now, :now, :now, 0)
        ON CONFLICT (idp_issuer, idp_subject) DO UPDATE
           SET display_name = COALESCE(EXCLUDED.display_name, app_user.display_name),
               email        = COALESCE(EXCLUDED.email, app_user.email),
               last_login_at = EXCLUDED.last_login_at,
               updated_at    = EXCLUDED.updated_at,
               version      = app_user.version + 1
        RETURNING id, active
        """;

    public AppUserProvisioningService(
            EntityManager entityManager,
            Clock clock
    ) {
        this.entityManager = entityManager;
        this.clock = clock;
    }

    @Transactional
    public ProvisionedUser provision(
            String issuer,
            String subject,
            String displayName,
            String email
    ) {
        Objects.requireNonNull(issuer, "issuer");
        Objects.requireNonNull(subject, "subject");
        if (AppUserConstants.SYSTEM_ISSUER.equals(issuer)) {
            throw new IllegalArgumentException("Reserved issuer cannot be provisioned: " + issuer);
        }
        var now = OffsetDateTime.now(clock);

        Object[] row = (Object[])entityManager.createNativeQuery(UPSERT_SQL)
                .setParameter("id", UUID.randomUUID())
                .setParameter("issuer", issuer)
                .setParameter("subject", subject)
                .setParameter("displayName", displayName)
                .setParameter("email", email)
                .setParameter("now", now)
                .getSingleResult();
        return new ProvisionedUser((UUID)row[0], (Boolean)row[1]);
    }
}