package org.skaria.rentalmanagement.shared.identity;

import java.util.UUID;

/**
 * SPI that every module uses to find out who is performing the current operation.
 *
 * <p>This interface lives in {@code rental-shared} so that modules like
 * {@code rental-core} can depend on it without taking a compile-time dependency
 * on {@code rental-identity} or Spring Security.  The concrete implementation
 * lives in {@code rental-identity} and is registered as a Spring bean; it is
 * wired into the other modules at runtime by {@code rental-app}.</p>
 *
 * <h2>Contract</h2>
 * <ul>
 *   <li>Returns the UUID primary key of the {@code app_user} row for the
 *       currently authenticated user.</li>
 *   <li>Returns the fixed <em>system-actor UUID</em>
 *       ({@code 00000000-0000-0000-0000-000000000001}) when no user is logged
 *       in (scheduled jobs, Flyway callbacks, background processing).</li>
 *   <li>Must <strong>never</strong> return {@code null}.  Callers that write to
 *       the database rely on this guarantee for the no-nullable-actors rule.</li>
 *   <li>Throws {@link IllegalStateException} if an authenticated request reaches
 *       this method but the principal type is not recognised — this indicates a
 *       misconfigured security filter chain rather than a user error.</li>
 * </ul>
 */
public interface CurrentActorProvider {

    /**
     * Fixed UUID for the system actor seeded in Flyway V1.
     * Use this constant in services and tests instead of hardcoding the value.
     */
    UUID SYSTEM_ACTOR_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    /**
     * Returns the UUID of the current actor.
     *
     * @return never {@code null}
     * @throws IllegalStateException if the security context is in an unexpected state
     */
    UUID currentActorId();
}
